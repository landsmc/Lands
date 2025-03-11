package net.server.lands.engine.api.pix.objects.category;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.pix.cache.PixCache;
import org.bukkit.Material;

@Getter
public class PixCategory {

    private final String name, id;
    private final Item icon;

    public PixCategory(JsonObject json) {
        this.name = json.get("name").getAsString();
        this.id = json.get("id").getAsString();

        this.icon = json.has("icon") ? Item.deserialize(json.get("icon").getAsString()) : Item.of(Material.WEB);
    }

    public static PixCategory normal() {
        return PixCache.getCategory("RANK");
    }
}
