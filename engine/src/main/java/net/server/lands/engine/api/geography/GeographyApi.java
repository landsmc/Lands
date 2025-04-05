package net.server.lands.engine.api.geography;

import com.google.gson.JsonObject;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.geography.builder.GeographyBuilder;
import net.server.lands.engine.util.list.cache.CacheProvider;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static net.server.lands.engine.util.list.JsonUtil.getAsInt;
import static net.server.lands.engine.util.list.JsonUtil.getAsString;

public class GeographyApi {

    private static final String API_URL = "https://get.geojs.io/v1/ip/geo/%s.json";

    private final CacheProvider<String, GeographyBuilder> cache = new CacheProvider<>(this::requestGeographySync, Duration.ofMinutes(5), 1000);

    public CompletableFuture<GeographyBuilder> getGeography(String address) {
        Objects.requireNonNull(address, "O endereço não pode ser nulo.");

        return CompletableFuture.supplyAsync(() -> {
            try {
                return cache.getCache().get(address);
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
            HttpClient client = Engine.getHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(
                            API_URL,
                            address
                    )))
                    .header("User-Agent", Constant.REQUEST_USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int code = response.statusCode();

            if (code == 404)
                return GeographyBuilder.builder().build();

            if (code == 200) {
                JsonObject data = Engine.getGson().fromJson(response.body(), JsonObject.class);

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
