package net.server.lands.hub.architect.type.practice.menu;

import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.menu.navigation.arcade.ArcadeMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PracticeModeMenu extends Menu {

    public PracticeModeMenu(Player player) {
        super(player, "Selecionar modo", 5, 21);
    }

    @Override
    public void build() {
        clear();

        List<ArcadeType> arcadeList = ArcadeType.fromServer(ServerType.PRACTICE);

        if (arcadeList.isEmpty())
            addErrorButton("§cNão há modos...");
        else {

            page(arcadeList, 10, (arcade, slot) -> {

                List<String> lore = new ArrayList<>(arcade.getLore());

                lore.addAll(Arrays.asList(
                        "",
                        "§a" + Constant.ARROW_SYMBOL + " Clique para jogar!",
                        "§e" + Util.formatNumber(arcade.getPlayingNow()) + " jogando."
                ));

                add(slot, Item.of(arcade.getIcon(), "§a" + arcade.getName(), lore)
                        .amount(arcade.getSlot().ordinal())
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new ArcadeMenu(getPlayer(), arcade, this, false).build();
                        }));
            });
        }

        show();
    }
}
