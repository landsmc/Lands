package net.server.lands.engine.api.pix.plan;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.item.book.BookItem;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.category.PixCategory;
import net.server.lands.engine.api.pix.order.product.OrderProduct;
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

        // Configurando livro
        BookItem book = new BookItem();

        book.title(name);
        book.author(name);

        // Adicionando benefícios ao livro
        List<String> pages = new ArrayList<>();

        StringBuilder currentPage = new StringBuilder();
        int count = 0;

        for (String benefit : benefits) {
            if (count == 5) {
                pages.add(currentPage.toString());
                currentPage = new StringBuilder();
                count = 0;
            }

            currentPage.append("- ").append(benefit).append("\n");
            count++;
        }

        if (currentPage.length() > 0) {
            pages.add(currentPage.toString());
        }

        book.pages(pages.toArray(new String[0]));
        this.book = book;
    }

    public String getColoredName() {
        return color + name;
    }

    public String getBoldColorName() {
        return color + "§l" + name.toUpperCase();
    }
}
