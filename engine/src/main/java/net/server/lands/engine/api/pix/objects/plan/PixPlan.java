package net.server.lands.engine.api.pix.objects.plan;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.item.book.BookItem;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.objects.category.PixCategory;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
public class PixPlan {

    private final String name;
    private final ChatColor color;

    private final PixCategory category;

    private final Item icon;
    private final BookItem book;

    private final List<String> benefits = new ArrayList<>();
    private final List<OrderProduct> products = new ArrayList<>();

    public PixPlan(JsonObject data) {
        this.name = data.get("name").getAsString();
        this.color = Optional.of(ChatColor.valueOf(data.get("color").getAsString())).orElse(ChatColor.WHITE);

        this.category = PixCache.getCategory(data.get("category").getAsString());

        this.icon = data.has("icon") ? Item.deserialize(data.get("icon").getAsString()) : Item.of(Material.WEB);

        if (data.has("benefits"))
            data.getAsJsonArray("benefits").forEach(element -> benefits.add(element.getAsString()));

        if (data.has("products"))
            data.getAsJsonArray("products").forEach(element -> products.add(new OrderProduct(element.getAsJsonObject())));

        this.book = handleBook();
    }

    protected BookItem handleBook() {
        BookItem book = new BookItem();

        List<String> pages = new ArrayList<>();

        // Adicionando benefícios
        StringBuilder contents = new StringBuilder("   " + getBoldColorName() + "   \n\n");
        int index = 0;
        for (String benefit : benefits) {
            if (index == 5) {
                pages.add(contents.toString());

                contents = new StringBuilder();
                index = 0;
            }

            contents.append("§a").append(Constant.CHECK_SYMBOL)
                    .append(" §0").append(Util.color(benefit))
                    .append("\n");
            index++;
        }

        if (contents.length() > 0)
            pages.add(contents.toString());

        book.pages(pages.toArray(new String[0]));

        return book;
    }

    public String getColoredName() {
        return color + name;
    }

    public String getBoldColorName() {
        return color + "§l" + name.toUpperCase();
    }
}
