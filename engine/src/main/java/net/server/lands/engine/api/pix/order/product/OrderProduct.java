package net.server.lands.engine.api.pix.order.product;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

@Getter
public class OrderProduct {

    private final String name;
    private final Item icon;

    private final String category;
    private final List<String> commands;

    private final float price;

    public OrderProduct(JsonObject json) {
        this.name = json.has("name") ? json.get("name").getAsString() : "";
        this.icon = json.has("icon") ? Item.deserialize(json.get("icon").getAsString()) : Item.of(Material.AIR);

        this.category = json.has("category") ? json.get("category").getAsString() : "";

        List<String> commands = new ArrayList<>();

        if (json.has("commands")) {
            JsonArray commandsArray = json.get("commands").getAsJsonArray();

            commandsArray.forEach(element -> commands.add(element.getAsString()));

            this.commands = commands;
        } else
            this.commands = new ArrayList<>();

        this.price = json.has("price") ? json.get("price").getAsFloat() : 0;
    }

    public boolean isValid() {
        return !name.isEmpty() && price > 0;
    }

}
