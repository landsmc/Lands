package br.lands.dev.event.game.skit.menu;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.event.controller.SkitController;
import br.lands.dev.event.game.skit.menu.info.SkitInfoMenu;
import br.lands.dev.event.game.skit.Skit;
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
