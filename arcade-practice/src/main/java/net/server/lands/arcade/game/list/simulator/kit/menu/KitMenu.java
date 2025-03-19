package net.server.lands.arcade.game.list.simulator.kit.menu;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.arcade.game.list.simulator.kit.container.KitContainer;
import net.server.lands.arcade.user.provider.types.simulator.SimulatorUser;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KitMenu extends Menu {

    private final SimulatorUser user;

    public KitMenu(Player player) {
        super(player, "Selecionar kit", 4, 14);

        this.user = (SimulatorUser) SimulatorUser.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        List<Kit> kitList = new ArrayList<>(KitContainer.getKitList());

        if (kitList.isEmpty())
            addErrorButton(13, "§cNão há kits.");
        else {
            kitList.sort((a, b) -> {

                if (a.isNone())
                    return -1;
                else if (b.isNone())
                    return 1;
                else
                    return a.getName().compareToIgnoreCase(b.getName());

            });

            page(kitList, 10, (kit, slot) -> {

                boolean selected = user.isSelected(kit);

                Item item = kit.getIcon().clone();

                List<String> lore = new ArrayList<>(kit.getLore());

                lore.addAll(Arrays.asList(
                        "",
                        selected ? "§cSelecionado." : "§eClique para selecionar."
                ));

                item.name("§6" + kit.getName())
                        .lore(lore)
                        .click(event -> {

                            if (selected) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.SUCCESS);

                            Sidebar sidebar = user.getSidebar();

                            user.setKit(kit);

                            if (sidebar.hasRow("kit") && !kit.isNone())
                                sidebar.updateRow("kit", "Kit: §a" + kit.getName());
                            else
                                user.getArcade().handleSidebar(user);

                            getPlayer().sendMessage("§aO kit '" + kit.getName() + "' foi selecionado.");
                        });

                add(slot, item);
            });
        }

        addCloseButton();

        show();
    }
}
