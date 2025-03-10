package net.server.lands.engine.bukkit.menu.store;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.category.PixCategory;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

public class StoreMenu extends Menu {

    private PixCategory category;

    public StoreMenu(Player player, PixCategory category) {
        super(player, "Seu Manoel: " + category.getName(), 6);

        this.category = category;
    }

    @Override
    public void build() {
        clear();

        handleCategories();
        handleProducts();

        show();
    }

    protected void handleCategories() {
        int slot = 1;
        for (PixCategory category : PixCache.getCategories()) {
            Item icon = category.getIcon().clone()
                    .name("§a" + category.getName())
                    .flags(ItemFlag.values())
                    .lore("",
                            "§eClique para ver.")
                    .click(event -> {
                        this.category = category;

                        sound(MenuSound.SUCCESS);
                        build();
                    });

            if (isCategory(category))
                icon.unsafeEnchantment(Enchantment.DURABILITY, 1);

            add(slot, icon);

            slot++;
        }

        for (int glassSlot = 9; glassSlot < 17; glassSlot++) {
            boolean slotIsBelowCategory = (slot + 9) == glassSlot;

            add(glassSlot, Item.of(Material.STAINED_GLASS_PANE, slotIsBelowCategory ? 5 : 7, "§8↑ Categorias",
                    "§8↓ Produtos"));
        }
    }

    protected void handleProducts() {

    }

    protected boolean isCategory(PixCategory category) {
        return this.category.getId().equalsIgnoreCase(category.getId());
    }
}
