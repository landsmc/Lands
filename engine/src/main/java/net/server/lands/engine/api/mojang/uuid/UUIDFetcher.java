package net.server.lands.engine.api.mojang.uuid;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.server.lands.engine.Engine;
import net.server.lands.engine.util.list.Validator;
import net.server.lands.engine.util.list.cache.CacheProvider;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UUIDFetcher {

    private static final Logger LOGGER = Logger.getLogger(UUIDFetcher.class.getName());

    private static final List<String> APIS_URLS = ImmutableList.of(
            "https://api.mojang.com/users/profiles/minecraft/%s",
            "https://api.mcuuid.com/json/uuid/%s",
            "https://api.minetools.eu/uuid/%s"
    );

    private static final CacheProvider<String, UUID> cache = new CacheProvider<>(
            UUIDFetcher::fetchUUID,
            Duration.ofMinutes(5),
            1000
    );

    private static UUID fetchUUID(String name) {
        for (String apisUrl : APIS_URLS) {
            UUID uuid = request(apisUrl, name);

            if (uuid != null) return uuid;
        }

        return null;
    }

    private static UUID request(String api, String name) {
        try {
            URLConnection con = new URL(String.format(api, name)).openConnection();
            con.setRequestProperty("User-Agent", "Mozilla/5.0");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                JsonElement element = Engine.getParser().parse(reader);

                if (!element.isJsonObject()) return null;
                JsonObject object = element.getAsJsonObject();

                if (object.has("error")) {
                    LOGGER.warning("Erro ao buscar UUID: " + object.get("errorMessage").getAsString());
                    return null;
                }
                if (object.has("id")) {
                    return UUIDParser.parse(object.get("id").getAsString());
                }
                if (object.has("uuid")) {
                    JsonObject uuidObj = object.getAsJsonObject("uuid");
                    if (uuidObj.has("formatted")) {
                        return UUIDParser.parse(uuidObj.get("formatted").getAsString());
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Falha ao buscar UUID em: " + api, e);
        }
        return null;
    }

    public static boolean isPremium(String name) {
        return getUUID(name) != null;
    }

    public static UUID getUUID(String name) {
        if (name == null || name.isEmpty() || !Validator.isNickname(name)) return null;
        try {
            return cache.get(name);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Erro ao obter UUID do cache para " + name, e);
            return null;
        }
    }
}
