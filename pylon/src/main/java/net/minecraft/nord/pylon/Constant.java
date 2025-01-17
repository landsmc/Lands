package net.minecraft.nord.pylon;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Constant {

    /* Server Information */
    public static final String SERVER_NAME = System.getProperty("server_name", "Nord");
    public static final String SERVER_TITLE = "§6§l" + SERVER_NAME.toUpperCase();
    public static final String SERVER_PREFIX = SERVER_TITLE + " §7» §r";

    public static final String SOURCE_DIR = System.getProperty("source_dir", "net.minecraft.nord");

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
    public static final int ALT_LIMIT_SIZE = 3;

    public static final UUID CONSOLE_ID = new UUID(0, 0);

    public static final Set<UUID> SPECIAL_IDS = Stream.of(
            UUID.fromString("0300ef8b-2dbc-4dc7-bf34-e37b70a04fde") // CassioMartim
    ).collect(Collectors.toSet());

    /* Messages */
    public static final String PROFILE_LOAD_FAILED_MESSAGE = Constant.SERVER_TITLE + "\n\n"
            + "§cOcorreu um erro ao carregar a sua conta!"
            + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD;

    public static final String WITHOUT_COMMAND_PERMISSION_MESSAGE = "§cVocê não possui permissão para executar este comando.";
    public static final String ONLY_PLAYERS_EXECUTE_MESSAGE = "§cApenas jogadores podem executar este comando.";
}
