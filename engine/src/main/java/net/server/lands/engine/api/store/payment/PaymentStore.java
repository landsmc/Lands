package net.server.lands.engine.api.store.payment;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.server.lands.engine.api.store.payment.objects.category.PaymentCategory;
import net.server.lands.engine.api.store.payment.objects.coupon.PaymentCoupon;
import net.server.lands.engine.api.store.payment.objects.plan.PaymentPlan;
import net.server.lands.engine.api.store.payment.objects.product.PaymentProduct;
import net.server.lands.engine.util.list.JsonLoader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static net.server.lands.engine.util.list.JsonUtil.populateMap;

public class PaymentStore {

    private static JsonObject json;

    private final static Map<String, PaymentPlan> plansMap = new HashMap<>();
    private final static Map<String, PaymentCategory> categoryMap = new HashMap<>();

    private final static Map<String, PaymentCoupon> couponMap = new HashMap<>();

    static {
        json = JsonLoader.getObjectFromResource("/store.json");
        if (json == null) {
            json = createDefaultJson();
        }
        loadCaches();
    }

    private static JsonObject createDefaultJson() {
        JsonObject data = new JsonObject();

        data.addProperty("client_id", "");
        data.addProperty("client_secret", "");

        data.add("plans", new JsonArray());
        data.add("coupons", new JsonArray());
        data.add("categories", new JsonArray());

        return data;
    }

    private static void loadCaches() {
        populateMap(getCategoriesArray(), categoryMap, PaymentCategory::new, PaymentCategory::getId);
        populateMap(getCouponsArray(), couponMap, PaymentCoupon::new, PaymentCoupon::getName);
        populateMap(getPlansArray(), plansMap, PaymentPlan::new, PaymentPlan::getName);
    }

    public static String getClientId() {
        return json.has("client_id") ? json.get("client_id").getAsString() : "";
    }

    public static String getClientSecret() {
        return json.has("client_secret") ? json.get("client_secret").getAsString() : "";
    }

    private static JsonArray getPlansArray() {
        return json.getAsJsonArray("plans");
    }

    public static PaymentPlan getPlan(String name) {
        return plansMap.get(name.toLowerCase());
    }

    public static List<PaymentPlan> getPlans() {
        return new ArrayList<>(plansMap.values());
    }

    public static List<PaymentPlan> getPlans(PaymentCategory category) {
        String categoryId = category.getId().toLowerCase();
        return plansMap.values().stream()
                .filter(plan -> plan.getCategory().getId().equalsIgnoreCase(categoryId))
                .toList();
    }

    public static PaymentProduct getProduct(String id) {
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

    public static List<PaymentCategory> getCategories() {
        return new ArrayList<>(categoryMap.values());
    }

    public static PaymentCategory getCategory(String id) {
        return categoryMap.get(id.toLowerCase());
    }

    private static JsonArray getCouponsArray() {
        return json.getAsJsonArray("coupons");
    }

    public static List<PaymentCoupon> getCoupons() {
        return new ArrayList<>(couponMap.values());
    }

    public static PaymentCoupon getCoupon(String name) {
        return couponMap.get(name.toLowerCase());
    }
}
