package net.server.lands.engine.api.pix.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.server.lands.engine.api.pix.objects.category.PixCategory;
import net.server.lands.engine.api.pix.objects.coupon.Coupon;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import net.server.lands.engine.api.pix.objects.plan.PixPlan;
import net.server.lands.engine.util.list.JsonLoader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PixCache {

    private static JsonObject json;

    private final static Map<String, PixPlan> plansMap = new HashMap<>();
    private final static Map<String, PixCategory> categoryMap = new HashMap<>();

    private final static Map<String, Coupon> couponMap = new HashMap<>();

    static {
        json = JsonLoader.getObjectFromResource("/pix.json");
        if (json == null) {
            json = createDefaultJson();
        }
        loadCaches();
    }

    private static JsonObject createDefaultJson() {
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

        data.add("credentials", credentials);
        data.add("automatic", automatic);
        data.add("map", map);
        data.add("plans", new JsonArray());
        data.add("coupons", new JsonArray());
        data.add("categories", new JsonArray());

        return data;
    }

    private static void loadCaches() {
        getCategoriesArray().forEach(element -> {
            PixCategory category = new PixCategory(element.getAsJsonObject());
            categoryMap.put(category.getId().toLowerCase(), category);
        });

        getCouponsArray().forEach(element -> {
            Coupon coupon = new Coupon(element.getAsJsonObject());
            couponMap.put(coupon.getName().toLowerCase(), coupon);
        });

        getPlansArray().forEach(element -> {
            PixPlan plan = new PixPlan(element.getAsJsonObject());
            plansMap.put(plan.getName().toLowerCase(), plan);
        });
    }

    public static String getMarketPaidToken() {
        return json.has("token-market-paid") ? json.get("token-market-paid").getAsString() : "";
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

    private static JsonArray getPlansArray() {
        return json.getAsJsonArray("plans");
    }

    public static PixPlan getPlan(String name) {
        return plansMap.get(name.toLowerCase());
    }

    public static List<PixPlan> getPlans() {
        return new ArrayList<>(plansMap.values());
    }

    public static List<PixPlan> getPlans(PixCategory category) {
        String categoryId = category.getId().toLowerCase();
        return plansMap.values().stream()
                .filter(plan -> plan.getCategory().getId().equalsIgnoreCase(categoryId))
                .collect(Collectors.toList());
    }

    public static OrderProduct getProduct(String id) {
        String lowerId = id.toLowerCase();
        return getPlans().stream()
                .flatMap(plan -> plan.getProducts().stream())
                .filter(product -> product.getId().equalsIgnoreCase(lowerId))
                .findFirst()
                .orElse(null);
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
