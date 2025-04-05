package net.server.lands.engine.http.mercadopago;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.server.lands.engine.Engine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class MercadoPagoCheckout {

    private static final String
            PREFERENCES_URL = "https://api.mercadopago.com/checkout/preferences",
            PAYMENT_EXTERNAL_URL = "https://api.mercadopago.com/v1/payments/search?external_reference=%s",
            PAYMENT_URL = "https://api.mercadopago.com/v1/payments";

    public static String[] createPayment(String title, double price, String externalReference) {
        String accessToken = MercadoPagoTokenQuery.query();

        if (accessToken.isEmpty()) return null;

        try {
            HttpClient client = HttpClient.newHttpClient();

            // ---------- Etapa 1: Criar preferências para obter o init_point ----------
            Map<String, Object> itemData = new HashMap<>();

            itemData.put("title", title);
            itemData.put("unit_price", price);
            itemData.put("quantity", 1);
            itemData.put("currency_id", "BRL");

            Map<String, Object> payloadPreference = new HashMap<>();

            payloadPreference.put("items", List.of(itemData));
            payloadPreference.put("external_reference", externalReference);

            String payloadPreferenceJson = Engine.getGson().toJson(payloadPreference);

            HttpRequest preferenceRequest = HttpRequest.newBuilder()
                    .uri(URI.create(PREFERENCES_URL))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payloadPreferenceJson))
                    .build();

            HttpResponse<String> preferenceResponse = client.send(preferenceRequest, HttpResponse.BodyHandlers.ofString());

            if (preferenceResponse.statusCode() != 201) return null;

            JsonObject preferenceData = Engine.getGson().fromJson(preferenceResponse.body(), JsonObject.class);
            String initPoint = preferenceData.get("init_point").getAsString();

            // ---------- Etapa 2: Criar pagamento via PIX para obter QR Code ----------
            Map<String, Object> payloadPix = new HashMap<>();

            BigDecimal roundedPrice = BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
            payloadPix.put("transaction_amount", roundedPrice.doubleValue());

            payloadPix.put("description", title);
            payloadPix.put("payment_method_id", "pix");
            payloadPix.put("external_reference", externalReference);

            Map<String, String> payer = new HashMap<>();
            payer.put("email", "cassiaodrianosilva@gmail.com"); // email fictício

            payloadPix.put("payer", payer);

            String payloadPixJson = Engine.getGson().toJson(payloadPix);

            String idempotencyKey = UUID.randomUUID().toString();

            HttpRequest pixRequest = HttpRequest.newBuilder()
                    .uri(URI.create(PAYMENT_URL))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .header("X-Idempotency-Key", idempotencyKey)
                    .POST(HttpRequest.BodyPublishers.ofString(payloadPixJson))
                    .build();

            HttpResponse<String> pixResponse = client.send(pixRequest, HttpResponse.BodyHandlers.ofString());

            if (pixResponse.statusCode() != 201) return null;

            JsonObject pixData = Engine.getGson().fromJson(pixResponse.body(), JsonObject.class);
            JsonObject qrInfo = pixData.getAsJsonObject("point_of_interaction").getAsJsonObject("transaction_data");

            String qrCodeBase64 = qrInfo.get("qr_code").getAsString();

            return new String[]{qrCodeBase64, initPoint};

        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao gerar pagamento!", e);
        }

        return null;
    }

    public static String isPaid(String externalReference) {
        String accessToken = MercadoPagoTokenQuery.query();

        if (accessToken.isEmpty()) return null;

        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(String.format(PAYMENT_EXTERNAL_URL, externalReference)))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) return null;

            JsonObject data = Engine.getGson().fromJson(response.body(), JsonObject.class);

            if (!data.has("results")) return null;

            for (JsonElement element : data.getAsJsonArray("results")) {
                JsonObject object = element.getAsJsonObject();

                String status = object.has("status") ? object.get("status").getAsString() : "unknown";

                String transactionId = "N/A";

                if (object.has("transaction_details")) {
                    JsonObject details = object.getAsJsonObject("transaction_details");
                    if (details.has("transaction_id") && !details.get("transaction_id").isJsonNull()) {
                        transactionId = details.get("transaction_id").getAsString();
                    }
                }

                if (transactionId.equalsIgnoreCase("N/A") && !status.equalsIgnoreCase("approved"))
                    return null;

                return transactionId;
            }

        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao verificar pagamento!", e);
        }

        return null;
    }
}
