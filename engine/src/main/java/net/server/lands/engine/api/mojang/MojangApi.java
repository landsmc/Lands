package net.server.lands.engine.api.mojang;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.mojang.status.MojangStatus;
import net.server.lands.engine.api.skin.texture.SkinTexture;
import net.server.lands.engine.util.list.Validator;
import net.server.lands.engine.util.list.cache.CacheProvider;
import net.server.lands.engine.util.list.http.HttpRequest;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;

@Getter
public class MojangApi {

    /* API Caches */
    private final CacheProvider<UUID, SkinTexture> skinCache = new CacheProvider<>(this::requestSkinTexture, Duration.ofMinutes(2), 500);
    private final CacheProvider<String, MojangStatus> originalCache = new CacheProvider<>(this::requestOriginal, Duration.ofMinutes(10), 1000);
    private final CacheProvider<String, UUID> uuidCache = new CacheProvider<>(this::requestUuid, Duration.ofMinutes(5), 100);

    public UUID getUuid(String name) {
        Objects.requireNonNull(name, "O nome não pode ser nulo.");

        try {
            return uuidCache.getCache().get(name);
        } catch (Exception e) {
            return null;
        }
    }

    private UUID requestUuid(String name) {
        try {
            for (String apiUrl : Constant.PROFILE_APIS) {
                HttpRequest request = HttpRequest.get(String.format(apiUrl, name))
                        .readTimeout(Constant.REQUEST_READ_TIMEOUT)
                        .connectTimeout(Constant.REQUEST_CONNECT_TIMEOUT)
                        .userAgent(Constant.REQUEST_USER_AGENT)
                        .acceptJson();

                if (request.ok()) {
                    JsonObject data = Engine.getParser().parse(request.reader()).getAsJsonObject();

                    return Validator.parseUUID(data.get("id").getAsString());
                }

                if (request.noContent()) {
                    Engine.getLogger().log(Level.WARNING, "[Mojang] Não há conteúdo nas APIs para " + name + "!");
                    return null;
                }
            }
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "[Mojang] Erro ao requisitar UUID de " + name, e);
        }

        return null;
    }

    public MojangStatus isOriginal(String name) throws Exception {
        Objects.requireNonNull(name, "O nome não pode ser nulo.");

        return originalCache.getCache().get(name);
    }

    private MojangStatus requestOriginal(String name) {
        try {
            HttpRequest request = HttpRequest.get(String.format(Constant.PROFILE_APIS[1], name))
                    .readTimeout(Constant.REQUEST_READ_TIMEOUT)
                    .connectTimeout(Constant.REQUEST_CONNECT_TIMEOUT)
                    .userAgent(Constant.REQUEST_USER_AGENT)
                    .acceptJson();

            JsonElement element = Engine.getParser().parse(request.reader());

            if (element == null || element.isJsonNull() || !element.isJsonObject()) {
                Engine.getLogger().log(Level.SEVERE, "[Mojang] Requisição para " + name + " | Status: " + request.code());
                return MojangStatus.UNKNOWN;
            }

            JsonObject data = element.getAsJsonObject();

            if (!data.has("id") || data.get("id").isJsonNull()) {
                Engine.getLogger().log(Level.WARNING, "[Mojang] Nome de usuário inválido ou não encontrado: " + name);
                return MojangStatus.FAILED;
            }

            String id = data.get("id").getAsString();

            if (id.isEmpty()) return MojangStatus.FAILED;

            return MojangStatus.OK;
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "[Mojang] Erro ao tentar verificar autenticidade de " + name, e);
        }

        return MojangStatus.UNKNOWN;
    }

    public SkinTexture getSkinTexture(UUID id) {
        Objects.requireNonNull(id, "O UUID não pode ser nulo.");

        try {
            return skinCache.getCache().get(id);
        } catch (Exception e) {
            return null;
        }
    }

    private SkinTexture requestSkinTexture(UUID id) {
        HttpRequest request = HttpRequest.get(String.format(Constant.SESSION_SERVER_API_URL, id))
                .readTimeout(Constant.REQUEST_READ_TIMEOUT)
                .connectTimeout(Constant.REQUEST_CONNECT_TIMEOUT)
                .userAgent(Constant.REQUEST_USER_AGENT)
                .acceptJson();

        if (request.ok()) {
            JsonObject session = Engine.getParser().parse(request.reader()).getAsJsonObject();

            JsonObject properties = session.getAsJsonArray("properties").get(0).getAsJsonObject();

            String value = properties.get("value").getAsString(),
                    signature = properties.get("signature").getAsString();

            return new SkinTexture(value, signature);
        }

        return null;
    }
}
