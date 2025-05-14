package net.server.lands.event.menu.skit.info;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.util.list.serialization.Serialization;
import net.server.lands.event.skit.Skit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class SkitInfoMenu extends Menu {

    private final Skit skit;

    public SkitInfoMenu(Player player, Skit skit, Menu last) {
        super(player, "Kit - " + skit.getName(), last, 6);

        this.skit = skit;
    }

    @Override
    public void build() {
        clear();

        String data = skit.getData();

        String[] menu = data.split(" @ ");

        if (menu.length <= 1)
            addErrorButton("§cNão foi possível carregar o inventário.");
        else {
            String inside64 = menu[0], hotbar64 = menu[1];

            // Inserindo itens da hotbar
            List<ItemStack> hotbar = Serialization.itemStackArrayFromBase64(hotbar64);

            int slot = 36;
            for (ItemStack stack : hotbar) {
                if (slot > 44) return;

                if (stack == null)
                    stack = new ItemStack(Material.AIR);

                Item item = Item.of(stack.getType(), stack.getDurability(), stack.getAmount());

                item.updateMeta(stack.getItemMeta());

                add(slot, item);
                slot++;
            }

            // Inserindo itens internos
            List<ItemStack> inside = Serialization.itemStackArrayFromBase64(inside64);

            slot = 0;
            for (ItemStack stack : inside) {
                if (slot > 26) return;

                if (stack == null)
                    stack = new ItemStack(Material.AIR);

                Item item = Item.of(stack.getType(), stack.getDurability(), stack.getAmount());

                item.updateMeta(stack.getItemMeta());

                add(slot, item);
                slot++;
            }
        }

        for (int i = 0; i < 9; i++)
            add((getRows() - 3) * 9 + i, Item.of(Material.STAINED_GLASS_PANE, 7, " "), true);

        addBackButtons();

        show();
    }
}
