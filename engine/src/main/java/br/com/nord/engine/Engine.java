package br.com.nord.engine;

import br.com.nord.engine.backend.data.list.api.ClanData;
import br.com.nord.engine.backend.data.list.api.PunishmentData;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import lombok.Getter;
import lombok.Setter;
import br.com.nord.engine.api.geography.GeographyApi;
import br.com.nord.engine.api.mojang.MojangApi;
import br.com.nord.engine.backend.data.list.api.ArcadeData;
import br.com.nord.engine.backend.data.list.api.ReportData;
import br.com.nord.engine.backend.data.list.profile.ProfileData;
import br.com.nord.engine.backend.data.list.server.ServerData;
import br.com.nord.engine.backend.database.type.mongo.MongoDatabase;
import br.com.nord.engine.backend.database.type.redis.RedisDatabase;
import br.com.nord.engine.controller.list.MemberController;
import br.com.nord.engine.controller.list.ProfileController;
import br.com.nord.engine.profile.metadata.tag.cache.TagCacheLoader;
import br.com.nord.engine.server.Server;
import br.com.nord.engine.server.enums.ServerType;
import br.com.nord.engine.service.Service;

import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Copyright (c) 2025, Cássio Martim
 * Todos os direitos reservados.
 *
 * Este código-fonte é de uso restrito e está protegido pelas leis de direitos autorais.
 * A redistribuição, modificação ou uso não autorizado deste arquivo, no todo ou em parte,
 * é estritamente proibido sem a permissão expressa do autor.
 *
 * Para mais informações, entre em contato: cassioadrianosilva@gmail.com
 */
public class Engine {

    @Getter
    @Setter
    private static Service service;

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
    private static ReportData reportData;

    @Getter
    @Setter
    private static ProfileData profileData;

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
    private final static ProfileController profileController = new ProfileController();

    @Getter
    private final static MemberController memberController = new MemberController();

    @Getter
    private final static MojangApi mojang = new MojangApi();

    @Getter
    private final static GeographyApi geography = new GeographyApi();

    @Getter
    private final static Gson gson = new Gson();

    @Getter
    private final static JsonParser parser = new JsonParser();

    @Getter
    private final static Random random = new Random();

    public static void load(Logger logger, Service service, ServerData serverData) {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT-3"));

        setLogger(logger);
        setService(service);

        setServerData(serverData);

        /* Iniciando conexão com os bancos de dados */
        MongoDatabase mongo = new MongoDatabase(true);
        mongo.handle();

        RedisDatabase redis = new RedisDatabase(true);
        redis.handle();

        setMongo(mongo);
        setRedis(redis);

        // APIs
        setReportData(new ReportData(redis));
        setArcadeData(new ArcadeData(redis));
        setPunishmentData(new PunishmentData(mongo));
        setClanData(new ClanData(mongo, redis));

        // Users
        setProfileData(new ProfileData(mongo, redis, profileController));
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

    public static boolean isSpecial(UUID id) {
        return Constant.SPECIAL_IDS.contains(id);
    }
}
