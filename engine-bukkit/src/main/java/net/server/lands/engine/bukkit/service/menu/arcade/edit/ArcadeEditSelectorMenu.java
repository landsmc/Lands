package net.server.lands.engine.bukkit.service.menu.arcade.edit;

import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ArcadeEditSelectorMenu extends Menu {

    private final ServerType server;

    public ArcadeEditSelectorMenu(Player player, ServerType server) {
        super(player, "Selecionar inventário", 5, 21);

        this.server = server;
    }

    @Override
    public void build() {
        clear();

        List<ArcadeType> arcadeList = ArcadeType.list(arcade -> arcade.hasFlag(ArcadeFlag.MENU_CUSTOM)
                && (server == null || arcade.getServer() == server));

        if (arcadeList.isEmpty())
            addErrorButton("§cNão há inventários...");
        else {
            page(arcadeList, 10, (arcade, slot) -> {

                List<String> lore = new ArrayList<>(arcade.getLore());

                lore.addAll(Arrays.asList(
                        "",
                        "§eClique para editar."
                ));

                add(slot, Item.of(arcade.getIcon(), "§a" + arcade.getFullName(), lore)
                        .amount(arcade.getSlot().ordinal())
                        .flags(ItemFlag.values())
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new ArcadeEditMenu(getPlayer(), arcade, this).build();
                        }));
            });
        }

        addCloseButton();

        show();
    }
}
