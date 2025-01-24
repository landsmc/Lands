package br.minecraft.nord.engine.api.geography;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.gson.JsonObject;
import lombok.NonNull;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.api.geography.builder.GeographyBuilder;
import br.minecraft.nord.engine.util.list.http.HttpRequest;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import static br.minecraft.nord.engine.util.list.JsonUtil.getAsInt;
import static br.minecraft.nord.engine.util.list.JsonUtil.getAsString;

public class GeographyApi {

    private static final String API_URL = "https://get.geojs.io/v1/ip/geo/%s.json";

    private final LoadingCache<String, GeographyBuilder> cache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build(new CacheLoader<String, GeographyBuilder>() {
                public GeographyBuilder load(@NonNull String address) {
                    return requestGeographySync(address);
                }
            });

    public CompletableFuture<GeographyBuilder> getGeography(String address) {
        Objects.requireNonNull(address, "O endereço não pode ser nulo.");

        return CompletableFuture.supplyAsync(() -> {
            try {
                return cache.get(address);
            } catch (Exception e) {
                Engine.getLogger().log(Level.WARNING, "[Geography] Erro ao obter geografia para: " + address, e);
                return GeographyBuilder.builder().build();
            }
        });
    }

    private GeographyBuilder requestGeographySync(String address) {
        try {
            return performRequest(address);
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "[Geography] Erro ao tentar requisitar informações de " + address, e);
            return GeographyBuilder.builder().build();
        }
    }

    private GeographyBuilder performRequest(String address) {
        try {
            HttpRequest request = HttpRequest.get(String.format(API_URL, address))
                    .readTimeout(Constant.REQUEST_READ_TIMEOUT)
                    .connectTimeout(Constant.REQUEST_CONNECT_TIMEOUT)
                    .userAgent(Constant.REQUEST_USER_AGENT)
                    .acceptJson();

            int code = request.code();

            if (code == 404)
                return GeographyBuilder.builder().build();

            if (code == 200) {
                JsonObject data = Engine.getParser().parse(request.reader()).getAsJsonObject();

                String ip = getAsString(data, "ip"),
                        city = getAsString(data, "city"),
                        region = getAsString(data, "region"),
                        country = getAsString(data, "country"),
                        organization = getAsString(data, "organization"),
                        timezone = getAsString(data, "timezone");

                int asn = getAsInt(data, "asn");

                GeographyBuilder geography = GeographyBuilder.builder()
                        .ip(ip)
                        .city(city)
                        .region(region)
                        .country(country)
                        .organization(organization)
                        .timezone(timezone)
                        .asn(asn)
                        .build();

                return geography.isValid() ? geography : GeographyBuilder.builder().build();
            }
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "[Geography] Erro ao realizar request para: " + address, e);
        }

        return GeographyBuilder.builder().build();
    }
}
