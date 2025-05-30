package br.lands.dev.engine.api.store.payment.objects.product;

import br.lands.dev.engine.api.store.payment.objects.plan.PaymentPlan;
import br.lands.dev.engine.util.Util;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import br.lands.dev.engine.api.item.Item;
import lombok.ToString;
import net.md_5.bungee.api.ChatColor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@ToString
public class PaymentProduct {

    private final String name, id, description;

    private final String icon;

    private final PaymentPlan plan;
    private final double price;

    private final ChatColor color;

    private final List<String> benefits = new ArrayList<>(),
            lore = new ArrayList<>();

    private final Set<String> commands = new HashSet<>();

    public PaymentProduct(PaymentPlan plan, JsonObject json) {
        this.name = json.has("name") ? json.get("name").getAsString() : "";
        this.id = json.has("id") ? json.get("id").getAsString() : "";

        this.plan = plan;

        this.color = json.has("color") ? ChatColor.valueOf(json.get("color").getAsString()) : plan.getColor();

        this.description = json.has("description") ? json.get("description").getAsString() : "";

        this.icon = json.has("icon") ? json.get("icon").getAsString() : "WEB : 1";

        this.price = json.has("price") ? json.get("price").getAsFloat() : 0;

        if (json.has("commands")) {
            JsonArray commandsArray = json.get("commands").getAsJsonArray();

            commandsArray.forEach(element -> commands.add(Util.color(element.getAsString())));
        }

        if (json.has("lore")) {
            JsonArray loreArray = json.get("lore").getAsJsonArray();

            loreArray.forEach(element -> lore.add(Util.color(element.getAsString())));
        }

        if (json.has("benefits")) {
            JsonArray benefitsArray = json.get("benefits").getAsJsonArray();

            benefitsArray.forEach(element -> benefits.add(Util.color(element.getAsString())));
        }
    }

    public Item getIcon() {
        return Item.deserialize(this.icon);
    }

    public boolean isValid() {
        return !name.isEmpty() && price > 0;
    }
}
