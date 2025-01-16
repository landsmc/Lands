package net.minecraft.nord.pylon;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Constant {

    /* Server Information */
    public static final String SERVER_NAME = System.getProperty("server_name", "Nord");
    public static final String SERVER_TITLE = "§6§l" + SERVER_NAME.toLowerCase();
    public static final String SERVER_PREFIX = SERVER_TITLE + " §7» §r";

    /* Server URLs */
    public static final String SERVER_DOMAIN = System.getProperty("server_domain", SERVER_NAME.toLowerCase() + "mc.com.br");
    public static final String SERVER_WEBSITE = System.getProperty("server_website", "www." + SERVER_DOMAIN);

    public static final String SERVER_STORE = System.getProperty("server_store", SERVER_WEBSITE + "/loja");
    public static final String SERVER_DISCORD = System.getProperty("server_discord", "discord.gg/" + SERVER_NAME.toLowerCase());

    /* Database URLs */
    public static final String MONGO_DATABASE_NAME = SERVER_NAME.toLowerCase() + "_pylon";

    // Redis Channels
    public static final String REDIS_CHANNEL_PROFILE_FIELD_UPDATE = "redis-profile-field-update";

    public static final String[] REDIS_CHANNELS_LIST = new String[]{REDIS_CHANNEL_PROFILE_FIELD_UPDATE};

    /* Useful variables */
    public static final UUID CONSOLE_ID = new UUID(0, 0);

    public static final Set<UUID> SPECIAL_IDS = Stream.of(
            UUID.fromString("0300ef8b-2dbc-4dc7-bf34-e37b70a04fde") // CassioMartim
    ).collect(Collectors.toSet());
}
