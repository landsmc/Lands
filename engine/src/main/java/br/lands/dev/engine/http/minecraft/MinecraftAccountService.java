package br.lands.dev.engine.http.minecraft;

import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import com.google.gson.JsonObject;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.http.minecraft.objects.MinecraftStatus;
import br.lands.dev.engine.api.skin.texture.SkinTexture;
import com.mojang.authlib.properties.Property;
import redis.clients.jedis.Jedis;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

public class MinecraftAccountService {

    private static final String
            USER_ID_KEY = "user_id$",
            MOJANG_STATUS_KEY = "mojang_status$",
            SKIN_TEXTURE_KEY = "skin_texture$";

    private static final String
            MINECRAFT_USER_API = "https://api.mojang.com/users/profiles/minecraft/%s",
            SESSION_SERVER_API = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";

    private static final int REQUEST_DURATION = 10800;

    public static UUID getPlayerId(String userName) {
        userName = userName.toLowerCase();

        try (Jedis jedis = Engine.getRedis().getResource()) {

            if (jedis.exists(USER_ID_KEY + userName)) {
                return UUID.fromString(jedis.get(USER_ID_KEY + userName));
            }

            HttpClient client = Engine.getHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(
                            MINECRAFT_USER_API,
                            userName
                    )))
                    .header("User-Agent", Constant.REQUEST_USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) return null;

            JsonObject data = Engine.getGson().fromJson(response.body(), JsonObject.class);

            if (data == null || !data.has("id")) return null;

            String userId = data.get("id").getAsString()
                    .replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})",
                            "$1-$2-$3-$4-$5");

            jedis.setex(USER_ID_KEY + userName, REQUEST_DURATION, userId);

            return UUID.fromString(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static MinecraftStatus getMinecraftStatus(String userName) {
        userName = userName.toLowerCase();

        try (Jedis jedis = Engine.getRedis().getResource()) {

            if (jedis.exists(MOJANG_STATUS_KEY + userName)) {
                return MinecraftStatus.valueOf(jedis.get(MOJANG_STATUS_KEY + userName));
            }

            HttpClient client = Engine.getHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(
                            MINECRAFT_USER_API,
                            userName
                    )))
                    .header("User-Agent", Constant.REQUEST_USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int code = response.statusCode();

            MinecraftStatus status = switch (code) {
                case 200 -> MinecraftStatus.ORIGINAL;
                case 404 -> MinecraftStatus.PIRATE;
                default -> MinecraftStatus.ERROR;
            };

            jedis.setex(MOJANG_STATUS_KEY + userName, REQUEST_DURATION, status.name());

            return status;
        } catch (Exception ignored) {
            return MinecraftStatus.ERROR;
        }
    }

    public static SkinTexture getSkinTexture(UUID uniqueId) {
        Property property = null;

        try (Jedis jedis = Engine.getRedis().getResource()) {
            if (jedis.exists(uniqueId.toString() + ":textures"))
                property = Engine.getGson().fromJson(jedis.get(uniqueId + ":textures"), Property.class);
        }

        if (property == null) {
            String url = "https://sessionserver.mojang.com/session/minecraft/profile/" + uniqueId.toString() + "?unsigned=false";
            br.lands.dev.engine.util.http.HttpRequest httpRequest = br.lands.dev.engine.util.http.HttpRequest.get(url).connectTimeout(5000).readTimeout(5000).userAgent("Administrator/1.0.0").accept(br.lands.dev.engine.util.http.HttpRequest.CONTENT_TYPE_JSON);

            if (httpRequest.wasSuccessful()) {

                JsonObject json = httpRequest.json().getAsJsonObject();
                JsonObject prop = json.getAsJsonArray("properties").get(0).getAsJsonObject();

                try (Jedis jedis = Engine.getRedis().getResource()) {
                    jedis.setex(uniqueId + ":textures", 10800, prop.toString());
                }

                property = Engine.getGson().fromJson(prop, Property.class);
                if (property != null)
                    return new SkinTexture(property.getValue(), property.getSignature());
            }
        }

        return null;
    }
}