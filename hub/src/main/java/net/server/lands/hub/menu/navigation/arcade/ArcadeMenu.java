package net.server.lands.hub.menu.navigation.arcade;

import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.arcade.edit.ArcadeEditMenu;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

public class ArcadeMenu extends Menu {

    private final ArcadeType arcade;
    private final User user;

    private final boolean showSlots;

    public ArcadeMenu(Player player, ArcadeType arcade, Menu last, boolean showSlots) {
        super(player, "Jogar " + arcade.getName(), last, 3);

        this.arcade = arcade;
        this.user = (User) User.of(player.getUniqueId());

        this.showSlots = showSlots;
    }

    @Override
    public void build() {
        clear();

        if (showSlots) {
            int column = 4;
            for (Slot slot : arcade.getSlots()) {
                add(2, column, buildArcade(slot));

                column += 2;
            }
        } else {
            add(2, 3, buildArcade(arcade.getSlot()));

            add(2, 5, Item.of(Material.BOOK, "§aGuia", arcade.getLore()));
        }

        if (arcade.hasFlag(ArcadeFlag.MENU_CUSTOM))
            add(3, showSlots ? 9 : 7, Item.of(Material.ANVIL, "§aEditar inventário",
                            "§7Customize os itens que",
                            "§7aparecerão no seu inventário.",
                            "",
                            "§eClique para editar.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new ArcadeEditMenu(getPlayer(), arcade, this).build();
                    }));

        show();
    }

    protected Item buildArcade(Slot slot) {
        return Item.of(arcade.getIcon(), "§a" + arcade.getName() + " " + slot.getTag(),
                        "",
                        "§a" + Constant.ARROW_SYMBOL + " Clique para jogar!",
                        "§e" + Util.formatNumber(arcade.getPlayingNow()) + " jogando.")
                .amount(slot.ordinal())
                .flags(ItemFlag.values())
                .click(event -> {
                    close();
                    sound(MenuSound.SUCCESS);

                    user.getProfile().redirectTo(arcade);
                });
    }
}
