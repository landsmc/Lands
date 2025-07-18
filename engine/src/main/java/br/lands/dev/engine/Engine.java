package br.lands.dev.engine;

import br.lands.dev.engine.backend.data.list.api.*;
import br.lands.dev.engine.backend.data.list.member.list.*;
import com.google.common.base.Joiner;
import com.google.gson.*;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.api.geography.GeographyApi;
import br.lands.dev.engine.backend.data.list.profile.AccountData;
import br.lands.dev.engine.backend.data.list.server.RouteData;
import br.lands.dev.engine.backend.data.list.server.ServerData;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import br.lands.dev.engine.controller.list.CollectibleController;
import br.lands.dev.engine.controller.list.MemberController;
import br.lands.dev.engine.controller.list.AccountController;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.enums.ServerStyle;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.executor.Executor;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.http.HttpClient;
import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Copyright © 2025, Cássio Martim
 * Todos os direitos reservados.
 * <p>
 * Este código-fonte é de uso restrito e está protegido pelas leis de direitos autorais.
 * A redistribuição, modificação ou uso não autorizado deste arquivo, no todo ou em parte,
 * é estritamente proibido sem a permissão expressa do autor.
 * <p>
 * Para mais informações, entre em contato: cassioadrianosilva@gmail.com
 */
public class Engine {
    public static final Joiner JOINER = Joiner.on(" ");

    @Getter
    @Setter
    private static JavaPlugin javaPlugin;

    @Getter
    @Setter
    private static Executor executor;

    @Getter
    @Setter
    private static Logger logger;

    @Getter
    @Setter
    private static MongoDatabase mongo;

    @Getter
    @Setter
    private static RedisDatabase redis;

    @Getter
    @Setter
    private static ServerData serverData;

    @Getter
    @Setter
    private static ServerType serverType = ServerType.PROXY;

    @Getter
    @Setter
    private static int serverId = 0;

    @Getter
    @Setter
    private static int serverPort = 25565;

    @Getter
    @Setter
    private static int bukkitVersion = 0;

    @Getter
    @Setter
    private static PaymentData paymentData;

    @Getter
    @Setter
    private static ReportData reportData;

    @Getter
    @Setter
    private static AccountData accountData;

    @Getter
    @Setter
    private static ArcadeData arcadeData;

    @Getter
    @Setter
    private static PunishmentData punishmentData;

    @Getter
    @Setter
    private static ClanData clanData;

    @Getter
    @Setter
    private static RouteData routeData;

    @Getter
    @Setter
    private static PartyData partyData;

    @Getter
    @Setter
    private static ReconnectData reconnectData;

    @Getter
    @Setter
    private static HubData hubData;

    @Getter
    @Setter
    private static PracticeData practiceData;

    @Getter
    @Setter
    private static RedirectData redirectData;

    @Getter
    @Setter
    private static PvPData pvpData;

    @Getter
    @Setter
    private static AuthData authData;

    @Getter
    @Setter
    private static AquaticData aquaticData;

    @Getter
    @Setter
    private static BedData bedData;

    @Getter
    @Setter
    private static RescueData rescueData;

    @Getter
    private final static AccountController accountController = new AccountController();

    @Getter
    private final static MemberController memberController = new MemberController();

    @Getter
    private final static CollectibleController collectibleController = new CollectibleController();

    @Getter
    private final static GeographyApi geography = new GeographyApi();

    @Getter
    private final static Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Getter
    private final static JsonParser parser = new JsonParser();

    @Getter
    private final static Random random = new Random();

    @Getter
    private final static HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public static void load(Logger logger, Executor executor, ServerData serverData) {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT-3"));

        setLogger(logger);
        setExecutor(executor);

        setServerData(serverData);

        /* Iniciando conexão com os bancos de dados */
        MongoDatabase mongo = new MongoDatabase(
                Constant.MONGO_CONNECTION_URL,
                Constant.MONGO_DATABASE_NAME.toLowerCase());

        mongo.handle();

        RedisDatabase redis = new RedisDatabase(false);
        redis.handle();

        setMongo(mongo);
        setRedis(redis);

        // APIs
        setPaymentData(new PaymentData(mongo, redis));

        setReportData(new ReportData(redis));
        setArcadeData(new ArcadeData(redis));
        setPunishmentData(new PunishmentData(mongo, redis));
        setClanData(new ClanData(mongo, redis));
        setReconnectData(new ReconnectData(redis));

        setPartyData(new PartyData(redis));
        setRouteData(new RouteData(redis));

        setRedirectData(new RedirectData(redis));
        setRescueData(new RescueData(mongo));

        // Users
        setAccountData(new AccountData(mongo, redis, accountController));

        // Members
        setHubData(new HubData(mongo, redis));
        setPracticeData(new PracticeData(mongo, redis));
        setPvpData(new PvPData(mongo, redis));
        setAuthData(new AuthData(mongo, redis));
        setAquaticData(new AquaticData(mongo, redis));
        setBedData(new BedData(mongo, redis));
    }

    public static void unload() {
        try {
            if (serverData != null) {
                serverData.stop();
            }
        } catch (Exception e) {
            logger.warning("Erro ao parar o servidor: " + e.getMessage());
        }

        try {
            if (mongo != null) {
                mongo.disconnect();
            }
        } catch (Exception e) {
            logger.warning("Erro ao desconectar do MongoDB: " + e.getMessage());
        }

        try {
            if (redis != null) {
                redis.disconnect();
            }
        } catch (Exception e) {
            logger.warning("Erro ao desconectar do Redis: " + e.getMessage());
        }
    }

    public static Server getLocalServer() {
        return serverData.local();
    }

    public static boolean isArcadeServer() {
        return serverType.isStyle(ServerStyle.ARCADE_GAMES);
    }

    public static boolean isSpecial(UUID id) {
        return Constant.SPECIAL_IDS.contains(id);
    }
}
