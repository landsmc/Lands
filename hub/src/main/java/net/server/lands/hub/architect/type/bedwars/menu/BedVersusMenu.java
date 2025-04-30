package net.server.lands.hub.architect.type.bedwars.menu;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class BedVersusMenu extends Menu {

    public BedVersusMenu(Player player) {
        super(player, ServerType.BEDWARS.getName() + " 1v1/2v2/3v3/4v4", 3);
    }

    @Override
    public void build() {
        clear();

        List<ArcadeType> list = ArcadeType.list(arcade -> arcade.getServer().equals(ServerType.BEDWARS)
                && arcade.name().contains("VERSUS"));

        if (list.isEmpty())
            addErrorButton("§cNão há modos de versus...");
        else {
            int slot = 10;
            for (ArcadeType arcade : list) {

                int finalSlot = slot;
                add(slot, Item.of(Material.getMaterial(arcade.getIconId()), "§a" + arcade.getName(),
                                "§7" + Util.formatNumber(Engine.getArcadeData().getCurrentPlayers(arcade)) + " jogando agora!")
                        .amount(arcade.getSlots().get(0).ordinal())
                        .updater(view -> {
                            if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                            Item item = getContents().get(finalSlot);

                            if (item != null) {
                                List<String> lore = item.getMeta().getLore();

                                lore.set(0, "§7" + Util.formatNumber(Engine.getArcadeData().getCurrentPlayers(arcade)) + " jogando agora!");

                                item.lore(lore);

                                view.setItem(finalSlot, item);
                                getPlayer().updateInventory();
                            }
                        })
                        .click(event -> {
                            close();
                            sound(MenuSound.PAGINATED);

                            new BedNormalNavigationMenu(getPlayer(), arcade, this).build();
                        }));

                slot += 2;
            }
        }

        show();
    }
}