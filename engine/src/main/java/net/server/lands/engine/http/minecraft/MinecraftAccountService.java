package net.server.lands.engine.http.minecraft;

import com.google.gson.JsonObject;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.http.minecraft.objects.MinecraftStatus;
import net.server.lands.engine.api.skin.texture.SkinTexture;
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

    private static final int REQUEST_DURATION = 86400;

    public static UUID getPlayerId(String userName) {
        // Tornando o nome único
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

            UUID id = UUID.fromString(userId);

            jedis.setex(USER_ID_KEY + userName, REQUEST_DURATION, id.toString());

            return id;
        } catch (Exception e) {
            return null;
        }
    }

    public static MinecraftStatus getMinecraftStatus(String userName) {
        // Tornando o nome único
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

    public static SkinTexture getSkinTexture(UUID playerId) {

        try (Jedis jedis = Engine.getRedis().getResource()) {

            if (jedis.exists(SKIN_TEXTURE_KEY + playerId)) {
                String data = jedis.get(SKIN_TEXTURE_KEY + playerId);

                return Engine.getGson().fromJson(data, SkinTexture.class);
            }

            HttpClient client = Engine.getHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(
                            SESSION_SERVER_API,
                            playerId.toString()
                    )))
                    .header("User-Agent", Constant.REQUEST_USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) return null;

            JsonObject data = Engine.getGson().fromJson(response.body(), JsonObject.class);

            if (data == null || !data.has("properties")) return null;

            JsonObject properties = data.getAsJsonArray("properties").get(0).getAsJsonObject();

            if (!(properties.has("value") || properties.has("signature")))
                return null;

            String value = properties.get("value").getAsString(), signature = properties.get("signature").getAsString();

            SkinTexture texture = new SkinTexture(value, signature);

            jedis.setex(SKIN_TEXTURE_KEY + playerId, REQUEST_DURATION, Engine.getGson().toJson(texture));

            return texture;
        } catch (Exception e) {
            return null;
        }
    }

}
