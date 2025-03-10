package net.server.lands.engine.api.pix.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.server.lands.engine.api.pix.category.PixCategory;
import net.server.lands.engine.api.pix.coupon.Coupon;
import net.server.lands.engine.api.pix.order.product.OrderProduct;
import net.server.lands.engine.util.list.JsonLoader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PixCache {

    private static JsonObject json;

    private final static Map<String, PixCategory> categoryMap = new HashMap<>();
    private final static Map<String, OrderProduct> productMap = new HashMap<>();

    private final static Map<String, Coupon> couponMap = new HashMap<>();

    static {
        json = JsonLoader.getObjectFromResource("/pix.json");

        if (json == null) {
            JsonObject data = new JsonObject();

            data.addProperty("token-market-paid", "...");

            JsonObject credentials = new JsonObject();

            credentials.addProperty("key", "+5551985166153");
            credentials.addProperty("name", "Cássio Martim");
            credentials.addProperty("debug", false);
            credentials.addProperty("map_send", true);

            JsonObject automatic = new JsonObject();

            automatic.addProperty("enabled", true);
            automatic.addProperty("interval", 10);
            automatic.addProperty("api-url", "https://loja.landsmc.com/notification.php");

            JsonObject map = new JsonObject();

            map.addProperty("name", "&aQR Code de Pagamento");
            map.add("lore", new JsonArray());
            map.addProperty("time-to-pay", 10);
            map.addProperty("interval", 60);

            // Adicionando datas
            data.add("credentials", credentials);
            data.add("automatic", automatic);
            data.add("map", map);

            data.add("products", new JsonArray());
            data.add("coupons", new JsonArray());
            data.add("categories", new JsonArray());

            json = data;
        }

        getCategoriesArray().forEach(element -> {
            PixCategory category = new PixCategory(element.getAsJsonObject());

            categoryMap.put(category.getId().toLowerCase(), category);
        });

        getProductsArray().forEach(element -> {
            OrderProduct product = new OrderProduct(element.getAsJsonObject());

            productMap.put(product.getName().toLowerCase(), product);
        });

        getCouponsArray().forEach(element -> {
            Coupon coupon = new Coupon(element.getAsJsonObject());

            couponMap.put(coupon.getName().toLowerCase(), coupon);
        });
    }

    public static String getMarketPaidToken() {
        return json.get("token-market-paid").getAsString();
    }

    private static JsonObject getCredentials() {
        return json.getAsJsonObject("credentials");
    }

    public static String getKey() {
        return getCredentials().get("key").getAsString();
    }

    public static String getName() {
        return getCredentials().get("name").getAsString();
    }

    public static boolean isDebug() {
        return getCredentials().get("debug").getAsBoolean();
    }

    public static boolean isMapSend() {
        return getCredentials().get("map_send").getAsBoolean();
    }

    private static JsonArray getCategoriesArray() {
        return json.getAsJsonArray("categories");
    }

    public static List<PixCategory> getCategories() {
        return new ArrayList<>(categoryMap.values());
    }

    public static PixCategory getCategory(String id) {
        return categoryMap.get(id.toLowerCase());
    }

    private static JsonArray getProductsArray() {
        return json.getAsJsonArray("products");
    }

    public static List<OrderProduct> getProducts() {
        return new ArrayList<>(productMap.values());
    }

    public static List<OrderProduct> getProducts(PixCategory category) {
        return getProducts().stream()
                .filter(product -> !product.getCategory().isEmpty() && product.getCategory().equalsIgnoreCase(category.getName()))
                .collect(Collectors.toList());
    }

    public static OrderProduct getProduct(String name) {
        return productMap.get(name.toLowerCase());
    }

    private static JsonObject getAutomatic() {
        return json.getAsJsonObject("automatic");
    }

    public static boolean isAutomaticEnabled() {
        return getAutomatic().get("enabled").getAsBoolean();
    }

    public static int getAutomaticInterval() {
        return getAutomatic().get("interval").getAsInt();
    }

    public static String getAutomaticApi() {
        return getAutomatic().get("api-url").getAsString();
    }

    private static JsonObject getMap() {
        return json.getAsJsonObject("map");
    }

    public static String getMapName() {
        return getMap().get("name").getAsString();
    }

    public static JsonArray getMapLore() {
        return getMap().get("lore").getAsJsonArray();
    }

    public static int getMapTimeToPay() {
        return getMap().get("time-to-pay").getAsInt();
    }

    public static int getMapInterval() {
        return getMap().get("interval").getAsInt();
    }

    private static JsonArray getCouponsArray() {
        return json.getAsJsonArray("coupons");
    }

    public static List<Coupon> getCoupons() {
        return new ArrayList<>(couponMap.values());
    }

    public static Coupon getCoupon(String name) {
        return couponMap.get(name.toLowerCase());
    }
}
