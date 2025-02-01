package net.server.lands.engine.api.mojang;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.mojang.status.MojangStatus;
import net.server.lands.engine.api.skin.texture.SkinTexture;
import net.server.lands.engine.util.list.Validator;
import net.server.lands.engine.util.list.http.HttpRequest;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class MojangApi {

    /* API URLs */
    private final String SESSION_SERVER_API_URL = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";

    private final String[] PROFILE_APIS = new String[]{
            "https://api.mojang.com/users/profiles/minecraft/%s",
            "https://api.minetools.eu/uuid/%s",
            "https://api.mcuuid.com/v1/uuid/%s"
    };

    /* API Caches */
    @Getter
    private final LoadingCache<UUID, SkinTexture> skinCache = CacheBuilder.newBuilder()
            .expireAfterWrite(2, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build(new CacheLoader<UUID, SkinTexture>() {
                public SkinTexture load(UUID id) {
                    return requestSkinTexture(id);
                }
            });

    @Getter
    private final LoadingCache<String, MojangStatus> originalCache = CacheBuilder.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build(new CacheLoader<String, MojangStatus>() {
                @Override
                public MojangStatus load(String name) {
                    return requestOriginal(name);
                }
            });

    @Getter
    private final LoadingCache<String, UUID> uuidCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build(new CacheLoader<String, UUID>() {
                @Override
                public UUID load(String name) {
                    return requestUuid(name);
                }
            });

    public UUID getUuid(String name) {
        Objects.requireNonNull(name, "O nome não pode ser nulo.");

        try {
            return uuidCache.get(name);
        } catch (Exception e) {
            return null;
        }
    }

    private UUID requestUuid(String name) {
        try {
            for (String apiUrl : PROFILE_APIS) {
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

        return originalCache.get(name);
    }

    private MojangStatus requestOriginal(String name) {
        try {
            HttpRequest request = HttpRequest.get(String.format(PROFILE_APIS[1], name))
                    .readTimeout(Constant.REQUEST_READ_TIMEOUT)
                    .connectTimeout(Constant.REQUEST_CONNECT_TIMEOUT)
                    .userAgent(Constant.REQUEST_USER_AGENT)
                    .acceptJson();

            JsonObject data = Engine.getParser().parse(request.reader()).getAsJsonObject();

            if (data == null) {
                Engine.getLogger().log(Level.SEVERE, "[Mojang] Requisição para " + name + " | Status: " + request.code());
                return MojangStatus.UNKNOWN;
            }

            String id = data.get("id").getAsString();

            if (id == null || id.isEmpty()) return MojangStatus.FAILED;

            return MojangStatus.OK;
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "[Mojang] Erro ao tentar verificar autenticidade de " + name, e);
        }

        return MojangStatus.UNKNOWN;
    }

    public SkinTexture getSkinTexture(UUID id) {
        Objects.requireNonNull(id, "O UUID não pode ser nulo.");

        try {
            return skinCache.get(id);
        } catch (Exception e) {
            return null;
        }
    }

    private SkinTexture requestSkinTexture(UUID id) {
        HttpRequest request = HttpRequest.get(String.format(SESSION_SERVER_API_URL, id))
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
