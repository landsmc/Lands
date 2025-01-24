package br.minecraft.nord.engine.bukkit.api.menu.item.book;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftMetaBook;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.List;

public class BookItemBuilder extends ItemStack {

    private final BookMeta meta = (BookMeta) getItemMeta();

    public BookItemBuilder() {
        super(Material.WRITTEN_BOOK);
    }

    public BookItemBuilder title(String title) {
        meta.setTitle(title);
        setItemMeta(meta);

        return this;
    }

    public BookItemBuilder author(String author) {
        meta.setAuthor(author);
        setItemMeta(meta);

        return this;
    }

    public BookItemBuilder page(int index, String page) {
        meta.setPage(index, page);
        setItemMeta(meta);

        return this;
    }

    public BookItemBuilder page(int index, TextComponent page) {
        meta.setPage(index, page.toString());
        setItemMeta(meta);

        return this;
    }

    public BookItemBuilder pages(String... pages) {
        meta.addPage(pages);
        setItemMeta(meta);

        return this;
    }

    public BookItemBuilder pageComponents(TextComponent... components) {
        try {
            List<IChatBaseComponent> pages = (List<IChatBaseComponent>) CraftMetaBook.class.getDeclaredField("pages").get(meta);
            IChatBaseComponent page = IChatBaseComponent.ChatSerializer.a(ComponentSerializer.toString(components));
            pages.add(page);

            setItemMeta(meta);
        } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException ex) {
            ex.printStackTrace();
        }

        return this;
    }
}