package net.server.lands.engine.api.pix.objects.order.product;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class OrderProduct {

    private final String name, id, description;
    private final Item icon;

    private final List<String> commands;

    private double price;

    public OrderProduct(JsonObject json) {
        this.name = json.has("name") ? json.get("name").getAsString() : "";
        this.id = json.has("id") ? json.get("id").getAsString() : "";

        this.description = json.has("description") ? json.get("description").getAsString() : "";

        this.icon = json.has("icon") ? Item.deserialize(json.get("icon").getAsString()) : Item.of(Material.WEB);

        this.price = json.has("price") ? json.get("price").getAsFloat() : 0;

        List<String> commands = new ArrayList<>();

        if (json.has("commands")) {
            JsonArray commandsArray = json.get("commands").getAsJsonArray();

            commandsArray.forEach(element -> commands.add(element.getAsString()));

            this.commands = commands;
        } else
            this.commands = new ArrayList<>();
    }

    public boolean isValid() {
        return !name.isEmpty() && price > 0;
    }

}
