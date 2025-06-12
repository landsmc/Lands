package br.lands.dev.engine.http.minecraft;

import com.google.gson.JsonObject;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.http.minecraft.objects.MinecraftStatus;
import br.lands.dev.engine.api.skin.texture.SkinTexture;
import lombok.AllArgsConstructor;
import lombok.Getter;
import redis.clients.jedis.Jedis;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;

public class MinecraftAccountService {

    private static final String
            USER_ID_KEY = "user_id$",
            MOJANG_STATUS_KEY = "mojang_status$",
            SKIN_TEXTURE_KEY = "skin_texture$";

    private static final String ASHCON_API = "https://api.ashcon.app/mojang/v2/user/%s";

    private static final int REQUEST_DURATION = 86400;

    private static final HttpClient ASYNC_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .executor(ForkJoinPool.commonPool())
            .build();

    private static final Executor REDIS_EXECUTOR = ForkJoinPool.commonPool();

    public static CompletableFuture<UUID> getPlayerIdAsync(String userName) {
        String lowerUserName = userName.toLowerCase();

        return CompletableFuture.supplyAsync(() -> {
                    try (Jedis jedis = Engine.getRedis().getResource()) {
                        if (jedis.exists(USER_ID_KEY + lowerUserName)) {
                            return UUID.fromString(jedis.get(USER_ID_KEY + lowerUserName));
                        }
                        return null;
                    } catch (Exception e) {
                        return null;
                    }
                }, REDIS_EXECUTOR)
                .thenCompose(cachedResult -> {
                    if (cachedResult != null) {
                        return CompletableFuture.completedFuture(cachedResult);
                    }

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(String.format(ASHCON_API, lowerUserName)))
                            .header("User-Agent", Constant.REQUEST_USER_AGENT)
                            .timeout(Duration.ofSeconds(8))
                            .GET()
                            .build();

                    return ASYNC_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                            .thenCompose(response -> {
                                if (response.statusCode() != 200) {
                                    return CompletableFuture.completedFuture(null);
                                }

                                try {
                                    JsonObject data = Engine.getGson().fromJson(response.body(), JsonObject.class);

                                    if (data == null || !data.has("uuid")) {
                                        return CompletableFuture.completedFuture(null);
                                    }

                                    String userId = data.get("uuid").getAsString()
                                            .replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})",
                                                    "$1-$2-$3-$4-$5");

                                    UUID id = UUID.fromString(userId);

                                    CompletableFuture.runAsync(() -> {
                                        try (Jedis jedis = Engine.getRedis().getResource()) {
                                            jedis.setex(USER_ID_KEY + lowerUserName, REQUEST_DURATION, id.toString());
                                        } catch (Exception ignored) {}
                                    }, REDIS_EXECUTOR);

                                    return CompletableFuture.completedFuture(id);

                                } catch (Exception e) {
                                    return CompletableFuture.completedFuture(null);
                                }
                            });
                });
    }

    public static CompletableFuture<MinecraftStatus> getMinecraftStatusAsync(String userName) {
        String lowerUserName = userName.toLowerCase();

        return CompletableFuture.supplyAsync(() -> {
                    try (Jedis jedis = Engine.getRedis().getResource()) {
                        if (jedis.exists(MOJANG_STATUS_KEY + lowerUserName)) {
                            return MinecraftStatus.valueOf(jedis.get(MOJANG_STATUS_KEY + lowerUserName));
                        }
                        return null;
                    } catch (Exception e) {
                        return null;
                    }
                }, REDIS_EXECUTOR)
                .thenCompose(cachedResult -> {
                    if (cachedResult != null) {
                        return CompletableFuture.completedFuture(cachedResult);
                    }

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(String.format(ASHCON_API, lowerUserName)))
                            .header("User-Agent", Constant.REQUEST_USER_AGENT)
                            .timeout(Duration.ofSeconds(8))
                            .GET()
                            .build();

                    return ASYNC_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                            .thenApply(response -> {
                                int code = response.statusCode();

                                MinecraftStatus status = switch (code) {
                                    case 200 -> MinecraftStatus.ORIGINAL;
                                    case 404 -> MinecraftStatus.PIRATE;
                                    default -> MinecraftStatus.ERROR;
                                };

                                CompletableFuture.runAsync(() -> {
                                    try (Jedis jedis = Engine.getRedis().getResource()) {
                                        jedis.setex(MOJANG_STATUS_KEY + lowerUserName, REQUEST_DURATION, status.name());
                                    } catch (Exception ignored) {}
                                }, REDIS_EXECUTOR);

                                return status;
                            })
                            .exceptionally(throwable -> MinecraftStatus.ERROR);
                });
    }

    public static CompletableFuture<SkinTexture> getSkinTextureAsync(UUID playerId) {
        return CompletableFuture.supplyAsync(() -> {
                    try (Jedis jedis = Engine.getRedis().getResource()) {
                        if (jedis.exists(SKIN_TEXTURE_KEY + playerId)) {
                            String data = jedis.get(SKIN_TEXTURE_KEY + playerId);
                            return Engine.getGson().fromJson(data, SkinTexture.class);
                        }
                        return null;
                    } catch (Exception e) {
                        return null;
                    }
                }, REDIS_EXECUTOR)
                .thenCompose(cachedResult -> {
                    if (cachedResult != null) {
                        return CompletableFuture.completedFuture(cachedResult);
                    }

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(String.format(ASHCON_API, playerId.toString())))
                            .header("User-Agent", Constant.REQUEST_USER_AGENT)
                            .timeout(Duration.ofSeconds(8))
                            .GET()
                            .build();

                    return ASYNC_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                            .thenCompose(response -> {
                                if (response.statusCode() != 200) {
                                    return CompletableFuture.completedFuture(null);
                                }

                                try {
                                    JsonObject data = Engine.getGson().fromJson(response.body(), JsonObject.class);

                                    if (data == null || !data.has("textures")) {
                                        return CompletableFuture.completedFuture(null);
                                    }

                                    JsonObject textures = data.get("textures").getAsJsonObject();

                                    if (!textures.has("raw")) {
                                        return CompletableFuture.completedFuture(null);
                                    }

                                    JsonObject raw = textures.get("raw").getAsJsonObject();

                                    String value = raw.get("value").getAsString();
                                    String signature = raw.get("signature").getAsString();

                                    SkinTexture texture = new SkinTexture(value, signature);

                                    CompletableFuture.runAsync(() -> {
                                        try (Jedis jedis = Engine.getRedis().getResource()) {
                                            jedis.setex(SKIN_TEXTURE_KEY + playerId, REQUEST_DURATION, Engine.getGson().toJson(texture));
                                        } catch (Exception ignored) {}
                                    }, REDIS_EXECUTOR);

                                    return CompletableFuture.completedFuture(texture);

                                } catch (Exception e) {
                                    return CompletableFuture.completedFuture(null);
                                }
                            });
                });
    }

    public static UUID getPlayerId(String userName) {
        try {
            return getPlayerIdAsync(userName).get();
        } catch (Exception e) {
            return null;
        }
    }

    public static MinecraftStatus getMinecraftStatus(String userName) {
        try {
            return getMinecraftStatusAsync(userName).get();
        } catch (Exception e) {
            return MinecraftStatus.ERROR;
        }
    }

    public static SkinTexture getSkinTexture(UUID playerId) {
        try {
            return getSkinTextureAsync(playerId).get();
        } catch (Exception e) {
            return null;
        }
    }
}