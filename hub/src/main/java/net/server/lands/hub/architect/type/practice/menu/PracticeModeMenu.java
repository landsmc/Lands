package net.server.lands.hub.architect.type.practice.menu;

import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.hub.menu.navigation.arcade.ArcadeMenu;
import net.server.lands.hub.menu.navigation.mode.ModeSelectorMenu;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PracticeModeMenu extends Menu {

    private final User target;

    public PracticeModeMenu(Player player, User target) {
        super(player, "Selecionar modo", 4, 14);

        this.target = target;
    }

    @Override
    public void build() {
        clear();

        List<ArcadeType> arcadeList = ArcadeType.fromServer(ServerType.PRACTICE, false);

        if (arcadeList.isEmpty())
            addErrorButton("§cNão há modos...");
        else {

            page(arcadeList, 10, (arcade, slot) -> {

                List<String> lore = new ArrayList<>(arcade.getLore());

                lore.addAll(Arrays.asList(
                        "",
                        "§eClique para jogar."
                ));

                add(slot, Item.of(arcade.getIcon(), "§a" + arcade.getName(), lore)
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new ArcadeMenu(getPlayer(), arcade, target, this).build();
                        }));
            });
        }

        if (target == null || target.getPlayer() == null)
            add(getTotalSlots() - 5, Item.of(Material.ARROW, "§aVoltar para modos",
                            "§eClique para voltar.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new ModeSelectorMenu(getPlayer()).build();
                    }));

        show();
    }
}
