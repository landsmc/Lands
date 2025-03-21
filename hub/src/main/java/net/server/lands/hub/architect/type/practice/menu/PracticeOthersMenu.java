package net.server.lands.hub.architect.type.practice.menu;

import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.hub.menu.navigation.arcade.ArcadeMenu;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PracticeOthersMenu extends Menu {

    public PracticeOthersMenu(Player player) {
        super(player, "Outros modos", 3, 7);
    }

    @Override
    public void build() {
        clear();

        List<ArcadeType> arcades = Arrays.asList(
                ArcadeType.PRACTICE_SOUP_1V1,
                ArcadeType.PRACTICE_GLADIATOR_1V1,
                ArcadeType.PRACTICE_BOXING_1V1,
                ArcadeType.PRACTICE_SKY_WARS_1V1);

        page(arcades, 10, (arcade, slot) -> {
            List<String> lore = new ArrayList<>(arcade.getLore());

            lore.addAll(Arrays.asList(
                    "",
                    "§eClique para jogar."
            ));

            add(slot, Item.of(arcade.getIcon(), "§a" + arcade.getName(), lore)
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new ArcadeMenu(getPlayer(), arcade, this).build();
                    }));
        });

        addCloseButton();

        show();
    }
}
