package net.server.lands.engine.backend.database.type.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.DatabaseCredentials;
import net.server.lands.engine.backend.database.DatabaseService;
import net.server.lands.engine.util.Util;
import org.bson.UuidRepresentation;

import java.time.Duration;
import java.time.Instant;
import java.util.regex.Pattern;

@Getter
public class MongoDatabase implements DatabaseService {

    private static final String PATTERN = "([01]?[0-9]{1,2}|2[0-4][0-9]|25[0-5])";

    private static final Pattern IP_PATTERN = Pattern
            .compile(PATTERN + "\\." + PATTERN + "\\." + PATTERN + "\\." + PATTERN);

    private final String url;

    private final DatabaseCredentials credentials;

    private MongoClient client;
    private com.mongodb.client.MongoDatabase database;

    public MongoDatabase(String url, String database) {
        this.url = url;

        this.credentials = DatabaseCredentials.builder().database(database).build();
    }

    public MongoDatabase(DatabaseCredentials credential) {
        this.url = (IP_PATTERN.matcher(credential.getHost()).matches()
                ? "mongodb://" + (credential.getUser() == null ? "" : credential.getUser() + ":" + credential.getPassword() + "@")
                + credential.getHost() + ":" + credential.getPort() + "/" + credential.getDatabase()
                + "?retryWrites=true&w=majority"
                : "mongodb+srv://" + ((credential.getUser() == null || credential.getUser().isEmpty()) ? "" : credential.getUser() + ":" + credential.getPassword() + "@")
                + credential.getHost() + ":" + credential.getPort() + "/"
                + credential.getDatabase() + "?retryWrites=true&w=majority");

        this.credentials = credential;
    }

    public MongoDatabase(boolean local) {
        this(local
                // Local
                ? DatabaseCredentials.builder()
                .host("127.0.0.1")
                .port(27017)
                .database(Constant.MONGO_DATABASE_NAME)
                .build()
                // Server
                : DatabaseCredentials.builder().build());
    }

    @Override
    public void handle() {
        Instant now = Instant.now();

        Engine.getLogger().info("Iniciando conexão com o MongoDB...");

        /* Efetuando Conexão */
        int maxRetries = 3;
        for (int i = 0; i < maxRetries; i++) {
            try {
                ConnectionString connectionString = new ConnectionString(url);

                MongoClientSettings settings = MongoClientSettings.builder()
                        .applyConnectionString(connectionString)
                        .applyToConnectionPoolSettings(builder -> builder.maxSize(50)) // Ajustar conforme necessário
                        .uuidRepresentation(UuidRepresentation.STANDARD)
                        .build();

                client = MongoClients.create(settings);
                database = client.getDatabase(credentials.getDatabase());

                break;
            } catch (Exception e) {
                Engine.getLogger().warning("Erro ao estabelecer conexão com o MongoDB. Tentativa " + (i + 1) + " de " + maxRetries);

                try {
                    Thread.sleep(1000); // Aguarda 1 segundo antes de tentar novamente
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        if (client == null)
            Engine.getLogger().severe("Não foi possível efetuar a conexão com o MongoDB após " + maxRetries + " tentativas. Verifique as credenciais.");
        else
            Engine.getLogger().info("Conexão com MongoDB efetuada com sucesso. (Tempo médio: " + Util.formatInstant(now) + ")");
    }

    @Override
    public void disconnect() {
        if (isConnected())
            client.close();
    }

    @Override
    public boolean isConnected() {
        return client != null;
    }
}
