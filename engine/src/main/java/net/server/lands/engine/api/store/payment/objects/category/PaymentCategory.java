package net.server.lands.engine.api.store.payment.objects.category;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.store.payment.PaymentStore;

@Getter
public class PaymentCategory {

    private final String name, id;
    private final String icon;

    public PaymentCategory(JsonObject json) {
        this.name = json.get("name").getAsString();
        this.id = json.get("id").getAsString();

        this.icon = json.has("icon") ? json.get("icon").getAsString() : "WEB : 1";
    }

    public Item getIcon() {
        return Item.deserialize(this.icon);
    }

    public static PaymentCategory normal() {
        return PaymentStore.getCategory("RANK");
    }
}
