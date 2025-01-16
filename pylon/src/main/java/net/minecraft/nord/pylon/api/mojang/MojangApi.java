package net.minecraft.nord.pylon.api.mojang;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.api.mojang.status.MojangStatus;
import net.minecraft.nord.pylon.api.skin.texture.SkinTexture;
import net.minecraft.nord.pylon.util.list.Validator;
import net.minecraft.nord.pylon.util.list.http.HttpRequest;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class MojangApi {

    /* Dados para requisições */
    private final String USER_AGENT = "Mozilla/5.0 (compatible; " + Constant.SERVER_NAME + "/1.0)";

    private final int TIMEOUT = 10000;
    private final int CONNECT_TIMEOUT = 15000;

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
            .expireAfterWrite(5, TimeUnit.MINUTES)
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

    public UUID getUuid(String name) throws Exception {
        Objects.requireNonNull(name, "O nome não pode ser nulo.");

        return uuidCache.get(name);
    }

    private UUID requestUuid(String name) {
        try {
            for (String apiUrl : PROFILE_APIS) {
                HttpRequest request = HttpRequest.get(String.format(apiUrl, name))
                        .readTimeout(TIMEOUT)
                        .connectTimeout(CONNECT_TIMEOUT)
                        .userAgent(USER_AGENT)
                        .acceptJson();

                if (request.ok()) {
                    JsonObject data = Pylon.getParser().parse(request.reader()).getAsJsonObject();

                    return Validator.parseUUID(data.get("id").getAsString());
                }

                if (request.noContent()) {
                    Pylon.getLogger().log(Level.WARNING, "[Mojang] Não há conteúdo nas APIs para " + name + "!");
                    return null;
                }
            }
        } catch (Exception e) {
            Pylon.getLogger().log(Level.SEVERE, "[Mojang] Erro ao requisitar UUID de " + name, e);
        }

        return null;
    }

    public MojangStatus isOriginal(String name) throws Exception {
        Objects.requireNonNull(name, "O nome não pode ser nulo.");

        return originalCache.get(name);
    }

    private MojangStatus requestOriginal(String name) {
        for (String apiUrl : PROFILE_APIS) {
            try {
                HttpRequest request = HttpRequest.get(String.format(apiUrl, name))
                        .readTimeout(TIMEOUT)
                        .connectTimeout(CONNECT_TIMEOUT)
                        .userAgent(USER_AGENT)
                        .acceptJson();

                int response = request.code();

                switch (response) {
                    case 404:
                        return MojangStatus.FAILED;
                    case 200:
                        return MojangStatus.OK;
                    default: {
                        Pylon.getLogger().log(Level.SEVERE, "[Mojang] Requisição para " + name + " | Código: " + response);
                        return MojangStatus.UNKNOWN;
                    }
                }

            } catch (Exception e) {
                Pylon.getLogger().log(Level.SEVERE, "[Mojang] Erro ao tentar verificar autenticidade de " + name, e);
            }
        }

        return MojangStatus.UNKNOWN;
    }

    public SkinTexture getSkinTexture(UUID id) throws Exception {
        Objects.requireNonNull(id, "O UUID não pode ser nulo.");

        return skinCache.get(id);
    }

    private SkinTexture requestSkinTexture(UUID id) {
        HttpRequest request = HttpRequest.get(String.format(SESSION_SERVER_API_URL, id))
                .readTimeout(TIMEOUT)
                .connectTimeout(CONNECT_TIMEOUT)
                .userAgent(USER_AGENT)
                .acceptJson();

        if (request.ok()) {
            JsonObject session = Pylon.getParser().parse(request.reader()).getAsJsonObject();

            JsonObject properties = session.getAsJsonArray("properties").get(0).getAsJsonObject();

            String value = properties.get("value").getAsString(),
                    signature = properties.get("signature").getAsString();

            return new SkinTexture(value, signature);
        }

        return null;
    }
}
