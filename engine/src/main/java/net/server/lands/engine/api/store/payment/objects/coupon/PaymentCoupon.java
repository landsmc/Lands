package net.server.lands.engine.api.store.payment.objects.coupon;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.util.list.TimeUtil;

import java.util.ArrayList;
import java.util.List;

@Getter
public class PaymentCoupon {

    private final String name;
    private final double discount;

    private final long validity;

    private final List<String> products;

    public PaymentCoupon(JsonObject data) {
        this.name = data.get("name").getAsString();
        this.discount = data.get("discount").getAsDouble();

        this.validity = TimeUtil.convertCreatedAt(data.get("validity").getAsString());

        this.products = new ArrayList<>();

        if (data.has("products")) {
            JsonArray productsArray = data.getAsJsonArray("products");

            productsArray.forEach(element -> products.add(element.getAsString()));
        }
    }

    public double getDiscount(double price) {
        return price * (discount / 100);
    }
}
