package br.lands.dev.engine.http.minecraft;

import br.lands.dev.engine.http.HttpRequest;
import com.google.gson.JsonObject;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.http.minecraft.objects.MinecraftStatus;
import br.lands.dev.engine.api.skin.texture.SkinTexture;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import redis.clients.jedis.Jedis;

import java.net.URI;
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

            UUID uniqueId = null;
            HttpRequest httpRequest = HttpRequest.get("https://api.mojang.com/users/profiles/minecraft/" + userName)
                    .connectTimeout(1500)
                    .readTimeout(10000)
                    .userAgent("Administrator/1.0.0")
                    .acceptJson();

            if (httpRequest.wasSuccessful()) {
                JsonObject jsonObject = new JsonParser().parse(httpRequest.reader()).getAsJsonObject();
                String rawUuid = jsonObject.get("id").getAsString()
                        .replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");

                jedis.setex(USER_ID_KEY + userName, REQUEST_DURATION, rawUuid);
                uniqueId = UUID.fromString(rawUuid);
            } else if (!httpRequest.noContent() && !httpRequest.notFound()) {
                try {
                    HttpRequest fallback = HttpRequest.get("https://api.ashcon.app/mojang/v2/user/" + userName)
                            .connectTimeout(1500)
                            .readTimeout(5000)
                            .userAgent("Administrator/1.0.0")
                            .acceptJson();

                    if (fallback.wasSuccessful()) {
                        JsonObject jsonObject = new JsonParser().parse(fallback.reader()).getAsJsonObject();
                        String rawUuid = jsonObject.get("uuid").getAsString();

                        jedis.setex(USER_ID_KEY + userName, REQUEST_DURATION, rawUuid);
                        uniqueId = UUID.fromString(rawUuid);
                    } else {
                        try {
                            HttpRequest request = HttpRequest.get("https://api.minecraftservices.com/minecraft/profile/lookup/name/" + userName)
                                    .connectTimeout(1500)
                                    .readTimeout(5000)
                                    .userAgent("Administrator/1.0.0")
                                    .acceptJson();
                            if (request.wasSuccessful()) {
                                JsonObject jsonObject = new JsonParser().parse(request.reader()).getAsJsonObject();
                                String rawUuid = jsonObject.get("id").getAsString()
                                        .replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");

                                jedis.setex(USER_ID_KEY + userName, REQUEST_DURATION, rawUuid);
                                uniqueId = UUID.fromString(rawUuid);
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            return uniqueId;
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

            HttpRequest request = HttpRequest.get(String.format(MINECRAFT_USER_API, userName))
                    .connectTimeout(1500)
                    .readTimeout(5000)
                    .userAgent("Administrator/1.0.0")
                    .acceptJson();

            MinecraftStatus status = switch (request.code()) {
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
            }
        }

        if (property == null) return null;

        return new SkinTexture(property.getValue(), property.getSignature());
    }
}