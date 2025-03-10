package net.server.lands.engine.api.pix.market;

import com.google.gson.JsonObject;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.order.PixOrder;
import net.server.lands.engine.api.pix.order.product.OrderProduct;
import org.bukkit.entity.Player;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;
import java.util.UUID;

public class MercadoPagoApi {

    private static final String API_URL = "https://api.mercadopago.com/v1/payments";

    public static String createPixPayment(Player player, OrderProduct product, float price) {
        String jsonBody = "{\r\n"
                + "  \"description\": \"" + product.getName() + "\",\r\n"
                + "  \"payer\": {\r\n"
                + "    \"entity_type\": \"individual\",\r\n"
                + "    \"type\": \"customer\",\r\n"
                + "    \"email\": \"" + player.getName() + "@" + Constant.SERVER_NAME.toLowerCase() + ".com\"\r\n"
                + "  },\r\n"
                + " \"external_reference\": \"" + player.getName() + "\","
                + "  \"payment_method_id\": \"pix\",\r\n"
                + "  \"transaction_amount\": " + String.format(Locale.ROOT, "%.2f", price) + ",\r\n"
                + "	\"notification_url\": \""
                + PixCache.getAutomaticApi() + "\"\r\n"
                + "}";

        try {
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + PixCache.getMarketPaidToken());
            connection.setRequestProperty("X-Idempotency-Key", UUID.randomUUID().toString());

            try (DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream())) {
                outputStream.writeBytes(jsonBody);
                outputStream.flush();
            }

            int statusCode = connection.getResponseCode();

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            if (statusCode != 201) {
                Engine.getLogger().info("[Pix/Market] Erro ao validar pix: \n" + statusCode + " - " + response);
                return null;
            }

            PixOrder order = Engine.getPixData().createOrder(player.getUniqueId(), product);

            JsonObject json = Engine.getParser().parse(response.toString()).getAsJsonObject();

            JsonObject poi = json.getAsJsonObject("point_of_interaction");

            return poi.getAsJsonObject("transaction_data").get("qr_code").getAsString();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public static Object[] getPayment(String id) {
        String responseMP = "";

        try {
            URL url = new URL(API_URL + "/" + id);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + PixCache.getMarketPaidToken());

            int statusCode = connection.getResponseCode();
            if (statusCode != 200) {
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            responseMP = response.toString();

            JsonObject json = Engine.getParser().parse(response.toString()).getAsJsonObject();

            String status = json.get("status").getAsString();

            if (!(status.equals("approved"))) return null;

            JsonObject details = json.getAsJsonObject("transaction_details");

            String pixId = details.get("transaction_id").getAsString().substring(3);
            double paid = details.get("total_paid_amount").getAsDouble();

            return new Object[]{pixId, paid};

        } catch (Exception e) {
            e.printStackTrace();

            if (PixCache.isDebug()) {
                Engine.getLogger().warning("---------> DEBUG PAGAMENTO <---------");
                Engine.getLogger().info("Pagamento: " + id);
                Engine.getLogger().info("Retorno do Mercado Pago:");
                Engine.getLogger().info(responseMP);
                Engine.getLogger().warning("---------> DEBUG PAGAMENTO <---------");
            }

        }
        return null;
    }
}
