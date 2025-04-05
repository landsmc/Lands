package net.server.lands.engine.api.store.payment.objects.product;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.api.item.Item;

import java.util.HashSet;
import java.util.Set;

@Getter
public class PaymentProduct {

    private final String name, id, description;

    private final String icon;

    private final double price;

    private final Set<String> commands = new HashSet<>();

    public PaymentProduct(JsonObject json) {
        this.name = json.has("name") ? json.get("name").getAsString() : "";
        this.id = json.has("id") ? json.get("id").getAsString() : "";

        this.description = json.has("description") ? json.get("description").getAsString() : "";

        this.icon = json.has("icon") ? json.get("icon").getAsString() : "WEB : 1";

        this.price = json.has("price") ? json.get("price").getAsFloat() : 0;

        if (json.has("commands")) {
            JsonArray commandsArray = json.get("commands").getAsJsonArray();

            commandsArray.forEach(element -> commands.add(element.getAsString()));
        }
    }

    public Item getIcon() {
        return Item.deserialize(this.icon);
    }

    public boolean isValid() {
        return !name.isEmpty() && price > 0;
    }
}
