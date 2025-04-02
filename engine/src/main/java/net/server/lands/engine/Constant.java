package net.server.lands.engine;

import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.util.list.StringUtil;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Constant {

    /* Server Information */
    public static final String ARROW_SYMBOL = "▶";
    public static final String ARROW_ALT_SYMBOL = "»";
    public static final String STAR_SYMBOL = "✦";
    public static final String CHECK_SYMBOL = "✔";
    public static final String HEART_SYMBOL = "❤";
    public static final String SQUARE_SYMBOL = "▪";

    public static final ChatColor SERVER_COLOR = ChatColor.GOLD;

    public static final String SOURCE_DIR = System.getProperty("source_dir", "net.server.lands");

    public static final String SERVER_NAME = System.getProperty("server_name", "Lands");
    public static final String SERVER_TITLE = SERVER_COLOR + "§l" + SERVER_NAME.toUpperCase();
    public static final String SERVER_PREFIX = SERVER_TITLE + " §7" + ARROW_ALT_SYMBOL + " §r";

    /* Server URLs */
    public static final String SERVER_DOMAIN = System.getProperty("server_domain", SERVER_NAME.toLowerCase() + "mc.com");
    public static final String SERVER_WEBSITE = System.getProperty("server_website", "www." + SERVER_DOMAIN);

    public static final String SERVER_STORE = System.getProperty("server_store", SERVER_WEBSITE + "/loja");
    public static final String SERVER_DISCORD = System.getProperty("server_discord", "dc." + SERVER_NAME.toLowerCase() + "mc.com");

    public static final String SERVER_TAB_HEADER = "\n " + SERVER_TITLE + " \n §e" + SERVER_WEBSITE + " \n";
    public static final String SERVER_TAB_FOOTER = "\n §6Loja: §e" + SERVER_STORE + " \n§6Discord: §e" + SERVER_DISCORD + " \n";

    /* Server Request */
    public static final String REQUEST_USER_AGENT = "Mozilla/5.0 (compatible; " + SERVER_NAME + "/1.0)";

    public static final int REQUEST_READ_TIMEOUT = 2000;
    public static final int REQUEST_CONNECT_TIMEOUT = 5000;

    /* APIs URLs */
    public static final String SESSION_SERVER_API_URL = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";

    public static final String[] PROFILE_APIS = new String[]{
            "https://api.mojang.com/users/profiles/minecraft/%s",
            "https://api.minetools.eu/uuid/%s",
            "https://api.mcuuid.com/v1/uuid/%s"
    };

    /* Server Prefixes */
    public static final String STAFF_CHAT_PREFIX = "§d(STAFF) §r";
    public static final String CLAN_CHAT_PREFIX = "§8(CLAN) §r";

    /* Database URLs */
    public static final String MONGO_DATABASE_NAME = SERVER_NAME.toLowerCase() + "_storage";
    public static final String SLIME_FILE_LOADER = "file";

    /* Redis Channels */
    public static final String REDIS_PROFILE_BACKUP_KEY = "profile_backup:";

    public static final String REDIS_CHANNEL_EXPIRATION = "__keyevent@0__:expired";
    public static final String REDIS_CHANNEL_PROFILE_FIELD_UPDATE = "redis-profile-field-update";
    public static final String REDIS_CHANNEL_PROFILE_ROUTE_SEND = "redis-profile-route-send";
    public static final String REDIS_CHANNEL_PROFILE_GROUP_CHANGE = "redis-profile-group-change";
    public static final String REDIS_CHANNEL_PROFILE_TAG_CHANGE = "redis-profile-tag-change";
    public static final String REDIS_CHANNEL_PROFILE_NICK_CHANGE = "redis-profile-nick-change";
    public static final String REDIS_CHANNEL_PROFILE_CLAN_MODIFY = "redis-profile-clan-modify";
    public static final String REDIS_CHANNEL_PROFILE_CLAN_INFO = "redis-profile-clan-info";
    public static final String REDIS_CHANNEL_PROFILE_COMMAND_PROCESS = "redis-profile-command-process";
    public static final String REDIS_CHANNEL_SERVER_COMMAND = "redis-server-command";
    public static final String REDIS_CHANNEL_ARCADE_ROUTE_SEARCH = "redis-arcade-route-search";
    public static final String REDIS_CHANNEL_PROFILE_SEND_GLOBAL_MESSAGE = "redis-profile-send-global";
    public static final String REDIS_CHANNEL_PROFILE_FRIEND_SEE_MESSAGE = "redis-profile-friend-see";
    public static final String REDIS_CHANNEL_PROFILE_TELEPORT_REQUEST_MESSAGE = "redis-profile-teleport-request";
    public static final String REDIS_CHANNEL_PROFILE_ARCADE_SEND_MESSAGE = "redis-profile-arcade-send";
    public static final String REDIS_CHANNEL_ARCADE_DUEL_MESSAGE = "redis-arcade-duel";

    public static final String[] REDIS_CHANNELS_LIST = new String[]{
            REDIS_CHANNEL_EXPIRATION, REDIS_CHANNEL_PROFILE_COMMAND_PROCESS, REDIS_CHANNEL_PROFILE_ROUTE_SEND,
            REDIS_CHANNEL_PROFILE_FIELD_UPDATE, REDIS_CHANNEL_PROFILE_GROUP_CHANGE, REDIS_CHANNEL_PROFILE_TAG_CHANGE,
            REDIS_CHANNEL_PROFILE_CLAN_MODIFY, REDIS_CHANNEL_PROFILE_CLAN_INFO, REDIS_CHANNEL_PROFILE_NICK_CHANGE,
            REDIS_CHANNEL_SERVER_COMMAND, REDIS_CHANNEL_ARCADE_ROUTE_SEARCH, REDIS_CHANNEL_PROFILE_SEND_GLOBAL_MESSAGE,
            REDIS_CHANNEL_PROFILE_FRIEND_SEE_MESSAGE, REDIS_CHANNEL_PROFILE_TELEPORT_REQUEST_MESSAGE, REDIS_CHANNEL_PROFILE_ARCADE_SEND_MESSAGE,
            REDIS_CHANNEL_ARCADE_DUEL_MESSAGE};

    /* Useful variables */
    public static final int ALT_LIMIT_SIZE = 3;

    public static final UUID CONSOLE_ID = new UUID(0, 0);

    public static final Set<UUID> SPECIAL_IDS = Stream.of(
            UUID.fromString("0300ef8b-2dbc-4dc7-bf34-e37b70a04fde"), // CassioMartim
            UUID.fromString("6cf7f2e2-9a63-4098-bf89-f4796a27886d"), // willzaum
            UUID.fromString("4ee02ae2-2edd-4958-91e8-2730e1115eb1") // FlezyCodes
    ).collect(Collectors.toSet());

    /* Cooldown Variables */
    public static final String TAG_COMMAND_COOLDOWN_KEY = "tag-cooldown";
    public static final String REPORT_COMMAND_COOLDOWN_KEY = "report-cooldown";
    public static final String NICK_CHANGE_COOLDOWN_KEY = "nick-cooldown";
    public static final String PLAY_COOLDOWN_KEY = "play-cooldown";
    public static final String CHAT_COOLDOWN_KEY = "chat-cooldown";

    /* Permission Variables */
    public static final String SKIN_ACCESS_PERMISSION = "engine.skin.access";
    public static final String CLAN_ACCESS_PERMISSION = "engine.clan.access";

    public static final String PARTY_SLOTS_PERMISSION = "engine.party.slots";

    /* Manoel Skin Values */
    public static final String MANOEL_SKIN_VALUE = "ewogICJ0aW1lc3RhbXAiIDogMTYwNDU0NTIwNjcxNiwKICAicHJvZmlsZUlkIiA6ICIxOTI1MjFiNGVmZGI0MjVjODkzMWYwMmE4NDk2ZTExYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJTZXJpYWxpemFibGUiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmFjOTBmOGJlMjM1YmZhM2Q1ODA0NzQ2NWUxZDIzZjBhZmY3MzZlZjFiOTQwMjg4NzI2NDM1MzJjMzU2MmQ3MyIKICAgIH0KICB9Cn0=";
    public static final String MANOEL_SKIN_SIGNATURE = "kLDVSRYRgiXgR5yB/BeDCKD1KgdTy+9vil3Naxy2yEG0KdGeP0rutjviCP8EOoOfvFlqMLuQvnIUQaKGP8hC8xSrPeKWfR57HVXZMSY51ZcThPSeGkasT9yAkkzAWIAzdBcqQmR9DsohgKfkka6ZIWTPyH/SCsVMakzbPd6IgQzFq4mN4AkDbrEsqwS2uupE1KF6vtyhJlL0m5AQw4KG0ey7BhKlUzckWK2nzVC5fFOKYNRu9O/YNgBGpQD2uixqEZj/n4jga4iv8aPVDrq5hx5JVDv3aSUPvsJ9ET/KSTAwnqz4lI3cmx6AV589xjKDFSJXRVdV6QDcchpaF+hla8VT9i9ZbUrnww3/wRWD0oh60gb8j5yEB4tgcKK9VCOpDrrWEGHyhwiheurp5nmAxySrBvJ0pG4wQR15Ol6a6AoaN+5aqw7UW3SD2u7zoJcpOxKMGkBWBA7ifsSPKNuog0n4PznN9X3DkNnZH6bCzGnZx31mzONY7ruPVoP3oxlEI31RZRT80pkdPkwuYa9xGFHFiC5+M5ISPkpI5HOaWlwEGLqG3Uwgt49QcgbdWY4JcMFcB2Ds50j7HO7l9iz77EY00cuGL+kRnQoMx4ad1KxffGupcMJSRp9Rd4a6J3IyZGSLAEPk9B46qSg6D9BICJUmQdpvHZN4dC3SMx3YIH4=";

    /* Messages */
    public static final String PROFILE_LOAD_FAILED_MESSAGE = Constant.SERVER_TITLE + "\n\n"
            + "§cOcorreu um erro ao carregar a sua conta!"
            + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD;

    public static final String TARGET_NOT_FOUND = "§cO alvo solicitado não foi encontrado.";

    public static final String WITHOUT_COMMAND_PERMISSION_MESSAGE = "§cVocê não possui permissão para executar este comando.";
    public static final String ONLY_PLAYERS_EXECUTE_MESSAGE = "§cApenas jogadores podem executar este comando.";
    public static final String SERVER_NOT_FOUND_MESSAGE = "§cNenhum servidor de %s encontrado.";

    public static final String ROUTE_INVALID_MESSAGE = "§cNenhuma rota foi encontrada.";
    public static final String ARCADE_INVALID_MESSAGE = "§cO jogo solicitado não foi encontrado.";
    public static final String ROOM_INVALID_MESSAGE = "§cNão há arenas disponíveis.";

    public static final String BAN_TEMPLATE_MESSAGE = StringUtil.StringHelper.makeCenteredMessage(
            SERVER_TITLE + "\n\n"
                    + "§cA sua conta está %s suspensa.\n"
                    + "§cMotivo: %s\n"
                    + "§cID: %s\n"
                    + "\n"
                    + "§eAdquira seu unban em §6" + SERVER_WEBSITE + "/unban\n"
                    + "§cPunição injusta? Contate-nos em: §e" + SERVER_DISCORD + "\n");
}
