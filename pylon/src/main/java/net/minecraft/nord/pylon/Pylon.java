package net.minecraft.nord.pylon;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.api.geography.GeographyApi;
import net.minecraft.nord.pylon.api.mojang.MojangApi;
import net.minecraft.nord.pylon.backend.data.list.api.ArcadeData;
import net.minecraft.nord.pylon.backend.data.list.api.ReportData;
import net.minecraft.nord.pylon.backend.data.list.profile.ProfileData;
import net.minecraft.nord.pylon.backend.data.list.server.ServerData;
import net.minecraft.nord.pylon.backend.database.type.mongo.MongoDatabase;
import net.minecraft.nord.pylon.backend.database.type.redis.RedisDatabase;
import net.minecraft.nord.pylon.controller.list.MemberController;
import net.minecraft.nord.pylon.controller.list.ProfileController;
import net.minecraft.nord.pylon.profile.metadata.tag.cache.TagCacheLoader;
import net.minecraft.nord.pylon.server.Server;
import net.minecraft.nord.pylon.server.enums.ServerType;
import net.minecraft.nord.pylon.service.Service;

import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import java.util.logging.Logger;

public class Pylon {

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

        // Users
        setProfileData(new ProfileData(mongo, redis, profileController));

        // Iniciando cache de tags
        TagCacheLoader.handle();
    }

    public static void unload() {
        if (serverData != null)
            serverData.stop();

        if (mongo != null)
            mongo.disconnect();

        if (redis != null)
            redis.disconnect();
    }

    public static Server getLocalServer() {
        return serverData.local();
    }

    public static boolean isSpecial(UUID id) {
        return Constant.SPECIAL_IDS.contains(id);
    }
}
