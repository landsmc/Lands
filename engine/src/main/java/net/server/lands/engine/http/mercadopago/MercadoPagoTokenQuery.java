package net.server.lands.engine.http.mercadopago;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.store.payment.PaymentStore;
import redis.clients.jedis.Jedis;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class MercadoPagoTokenQuery {

    private static final String
            CLIENT_ID = PaymentStore.getClientId(),
            CLIENT_SECRET = PaymentStore.getClientSecret(),
            MP_TOKEN_KEY = "mercadopago$token",
            MP_EXPIRATION_KEY = "mercadopago$expiration";

    @SuppressWarnings("unchecked")
    public static String query() {

        try (Jedis jedis = Engine.getRedis().getPool().getResource()) {

            if (jedis.exists(MP_TOKEN_KEY) && jedis.exists(MP_EXPIRATION_KEY)) {

                long expires = Long.parseLong(jedis.get(MP_EXPIRATION_KEY));

                // Token expirou
                if (expires <= System.currentTimeMillis())
                    jedis.del(MP_TOKEN_KEY, MP_EXPIRATION_KEY);
                else
                    return jedis.get(MP_TOKEN_KEY);
            }

            String api_url = "https://api.mercadopago.com/oauth/token",
                    requestBody = String.format(
                            "grant_type=client_credentials&client_id=%s&client_secret=%s",
                            CLIENT_ID, CLIENT_SECRET
                    );

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(api_url))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Map<String, Object> responseMap = Engine.getGson().fromJson(response.body(), Map.class);

                String accessToken = (String) responseMap.get("access_token");

                jedis.set(MP_TOKEN_KEY, accessToken);
                jedis.set(MP_EXPIRATION_KEY, String.valueOf(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(6)));

                return accessToken;
            }
        } catch (Exception ignored) {
        }

        return "";
    }
}
