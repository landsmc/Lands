package br.lands.dev.engine.api.store.payment.objects.plan;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.item.book.BookItem;
import br.lands.dev.engine.api.store.payment.PaymentStore;
import br.lands.dev.engine.api.store.payment.objects.category.PaymentCategory;
import br.lands.dev.engine.api.store.payment.objects.product.PaymentProduct;
import br.lands.dev.engine.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
public class PaymentPlan {

    private final String name;
    private final ChatColor color;

    private final PaymentCategory category;

    private final String icon;

    private final List<String> bookPages = new ArrayList<>();

    private final List<String> benefits = new ArrayList<>();
    private final List<PaymentProduct> products = new ArrayList<>();

    private final boolean unique;

    public PaymentPlan(JsonObject data) {
        this.name = data.get("name").getAsString();
        this.color = Optional.of(ChatColor.valueOf(data.get("color").getAsString())).orElse(ChatColor.WHITE);

        this.category = PaymentStore.getCategory(data.get("category").getAsString());

        this.icon = data.has("icon") ? data.get("icon").getAsString() : "WEB : 1";

        if (data.has("benefits"))
            data.getAsJsonArray("benefits").forEach(element -> benefits.add(element.getAsString()));

        if (data.has("products"))
            data.getAsJsonArray("products").forEach(element -> products.add(
                    new PaymentProduct(this, element.getAsJsonObject())));

        this.unique = data.has("unique") && data.get("unique").getAsBoolean();

        this.bookPages.addAll(handleBook());
    }

    public Item getIcon() {
        return Item.deserialize(this.icon);
    }

    public BookItem getBook() {
        BookItem book = new BookItem();

        book.pages(bookPages.toArray(new String[0]));

        return book;
    }

    protected List<String> handleBook() {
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

        if (!contents.isEmpty())
            pages.add(contents.toString());

        return pages;
    }

    public String getColoredName() {
        return color + name;
    }

    public String getBoldColorName() {
        return color + "§l" + name.toUpperCase();
    }
}
