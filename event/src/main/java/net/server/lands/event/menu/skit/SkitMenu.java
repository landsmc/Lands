package net.server.lands.event.menu.skit;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.event.controller.SkitController;
import net.server.lands.event.menu.skit.info.SkitInfoMenu;
import net.server.lands.event.skit.Skit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Comparator;
import java.util.List;

public class SkitMenu extends Menu {

    public SkitMenu(Player player) {
        super(player, "Kits disponíveis", 4, 14);
    }

    @Override
    public void build() {
        clear();

        List<Skit> skits = SkitController.find()
                .stream()
                .sorted(Comparator.comparing(Skit::getName))
                .toList();

        if (skits.isEmpty())
            addErrorButton("§cNão há kits disponíveis.");
        else
            page(skits, 10, (skit, slot) -> add(slot, Item.of(Material.PAPER, "§a" + skit.getName(),
                    "§eClique para ver mais.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new SkitInfoMenu(getPlayer(), skit, this).build();
                    })));

        addCloseButton();

        show();
    }
}
