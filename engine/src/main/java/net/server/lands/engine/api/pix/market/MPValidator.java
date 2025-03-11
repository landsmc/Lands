package net.server.lands.engine.api.pix.market;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.objects.order.PixOrder;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import org.bukkit.entity.Player;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class MPValidator {

    private static final String API_URL = "https://api.mercadopago.com/v1/payments/search"
            + "?sort=date_created&criteria=desc";

    public static void validate(Player player, String code) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + PixCache.getMarketPaidToken());

            int statusCode = connection.getResponseCode();

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            if (statusCode != 200) {
                Engine.getLogger().info("[Pix/Market] Erro ao validar pix: \n" + statusCode + " - " + response);
                return;
            }

            List<PixOrder> orders = Engine.getPixData().getAllOrders(player.getUniqueId());

            JsonObject json = Engine.getParser().parse(response.toString()).getAsJsonObject();

            // Iterate over transaction list to find which one has the provided ID
            for (JsonElement element : json.getAsJsonArray("results")) {
                JsonObject result = element.getAsJsonObject();

                JsonObject details = result.getAsJsonObject("transaction_details");

                if (details == null || !details.has("transaction_id")) continue;

                String transactionId = details.get("transaction_id").getAsString();

                if (!transactionId.startsWith("PIX") || !transactionId.substring(3).equals(code)) continue;

                double paid = details.get("total_paid_amount").getAsDouble();

                for (PixOrder order : orders) {
                    OrderProduct product = PixCache.getProduct(order.getProduct());

                    if (product == null) continue;
                    if (order.isValid()) continue;

                    if (Math.abs(order.getPrice() - paid) < 0.001) continue;

                    order.setTransactionId(code);

                    Engine.getService().runTask(() -> {
                        MapApi.removeUnpaidMap(player);

                        product.getCommands().forEach(command -> Engine.getService().execute(command.replace("{player}", player.getName())));
                    });
                }

                return;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
