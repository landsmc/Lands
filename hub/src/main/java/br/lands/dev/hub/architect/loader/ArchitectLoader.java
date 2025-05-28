package br.lands.dev.hub.architect.loader;

import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.JsonAPI;
import br.lands.dev.hub.architect.objects.JoinMessage;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.room.map.location.SignedLocation;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.list.loader.ClassLoader;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.logging.Level;

import static br.lands.dev.engine.util.list.bukkit.MapUtil.getSignedLocation;

@Getter
public class ArchitectLoader {

    private Architect architect;

    private static final Set<Architect> architects = new HashSet<>();

    static {
        for (Class<?> architectClass : ClassLoader.getClassesForPackage(Hub.getInstance(), Constant.SOURCE_DIR + ".hub.architect.type")) {
            if (Architect.class.isAssignableFrom(architectClass)) {
                try {
                    Architect architect = (Architect) architectClass.getDeclaredConstructor().newInstance();

                    architects.add(architect);
                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "Erro ao tentar registrar a arquitetura " + architectClass.getSimpleName(), e);
                }
            }
        }
    }

    public void handle(JavaPlugin plugin) {

        JsonObject config = JsonAPI.getObjectFromResource(plugin, "config.json");

        plugin.getLogger().info("Configurando...");

        if (config != null) {

            ServerType server = ServerType.fromName(config.get("server").getAsString());

            if (server == null) {
                server = ServerType.HUB;

                plugin.getLogger().warning("Nenhum tipo de Lobby encontrado, definindo HUB como padrão!");
            }

            // Carregando localizações
            List<SignedLocation> locations = loadLocations(config);

            // Carregando mensagens de entrada
            List<JoinMessage> joinMessages = loadJoinMessages(config);

            Architect architect = find(server);

            if (architect != null) {

                architect.getLocations().clear();
                architect.getLocations().addAll(locations);

                architect.getJoinMessages().clear();
                architect.getJoinMessages().addAll(joinMessages);

                this.architect = architect;
            } else {
                throw new IllegalArgumentException("Erro ao registrar a arquitetura. A arquitetura " + server + " não foi encontrada!");
            }

            plugin.getLogger().info("A configuração de arquitetura foi finalizada com sucesso!");
        }
    }

    private static List<SignedLocation> loadLocations(JsonObject config) {
        List<SignedLocation> locations = new ArrayList<>();

        JsonArray array = config.getAsJsonArray("locations");

        if (array != null) {
            for (JsonElement element : array) {

                if (!element.isJsonObject()) continue;

                SignedLocation signed = getSignedLocation(element);

                locations.add(signed);
            }
        }

        return locations;
    }

    private static List<JoinMessage> loadJoinMessages(JsonObject config) {
        List<JoinMessage> joinMessages = new ArrayList<>();

        JsonArray joinMessagesArray = config.getAsJsonArray("join_messages");

        if (joinMessagesArray != null) {
            for (JsonElement element : joinMessagesArray) {

                if (!element.isJsonObject()) continue;

                JsonObject data = element.getAsJsonObject();

                if (!data.has("content")) continue;

                JsonArray contentArray = data.getAsJsonArray("content");

                if (contentArray == null || !contentArray.isJsonArray()) continue;

                List<String> content = new ArrayList<>();

                contentArray.forEach(contentElement -> {
                    if (!contentElement.isJsonPrimitive()) return;

                    String text = contentElement.getAsString();

                    content.add(Util.color(text));
                });

                boolean enabled = data.has("enabled") && data.get("enabled").getAsBoolean();

                joinMessages.add(new JoinMessage(
                        String.join("\n", content),
                        enabled
                ));
            }
        }

        return joinMessages;
    }

    public static Architect find(ServerType server) {
        return architects.stream()
                .filter(search -> search.getServer().equals(server))
                .findFirst()
                .orElse(null);
    }
}