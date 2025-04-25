package net.server.lands.hub.menu.navigation.arcade;

import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.arcade.edit.ArcadeEditMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.bukkit.menu.arcade.map.MapSelectorMenu;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class ArcadeMenu extends Menu {

    private final ArcadeType arcade;

    private final User user, target;

    public ArcadeMenu(Player player, ArcadeType arcade, User target, Menu last) {
        super(player, "Jogar " + arcade.getName(), last, 4);

        this.arcade = arcade;

        this.user = (User) User.of(player.getUniqueId());
        this.target = target;
    }

    @Override
    public void build() {
        clear();

        List<Slot> slots = arcade.getSlots();

        if (slots.size() > 1) {
            int totalSlots = slots.size();

            int column = Math.max(1, 6 - totalSlots);

            for (Slot slot : slots) {
                ArcadeType arcade = ArcadeType.getArcadeWithSlot(this.arcade.getName(), slot);

                add(2, column, buildArcade(arcade));

                add(3, column, buildMapSelector(user.getProfile(), arcade));

                column += 2;
            }

        } else {
            add(2, 5, buildArcade(arcade));
            add(3, 5, buildMapSelector(user.getProfile(), arcade));
        }

        if (arcade.hasFlag(ArcadeFlag.MENU_CUSTOM))
            add(4, 9, Item.of(Material.ANVIL, "§aEditar inventário",
                            "§7Customize os itens que",
                            "§7aparecerão no seu inventário.",
                            "",
                            "§eClique para editar.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new ArcadeEditMenu(getPlayer(), arcade, this).build();
                    }));

        addBackButtons();

        show();
    }

    protected Item buildArcade(ArcadeType arcade) {
        Slot slot = arcade.getSlot();

        return Item.of(arcade.getIcon(), "§a" + (arcade.hasFlag(ArcadeFlag.NON_FULL_NAME) ? arcade.getName() : arcade.getFullName()),
                        "§eClique para jogar.")
                .amount(slot.ordinal())
                .flags(ItemFlag.values())
                .click(event -> {
                    close();
                    sound(MenuSound.SUCCESS);

                    Profile profile = user.getProfile();

                    // Se tiver duelo, enviar convite
                    if (target != null) {
                        Player player = target.getPlayer();

                        if (player == null) {
                            profile.send(Constant.TARGET_NOT_FOUND);
                            return;
                        }

                        getPlayer().performCommand(String.format("duel %s %s",
                                player.getName(),
                                arcade.name().toLowerCase()));
                    } else
                        profile.redirectTo(arcade);
                });
    }

    protected Item buildMapSelector(Profile profile, ArcadeType arcade) {
        Slot slot = arcade.getSlot();

        return Item.of(Material.EMPTY_MAP, "§aSelecionar mapa (" + slot.getTag() + ")",
                        "§7Disponível apenas",
                        "§7para jogadores " + GroupType.PRO.getColoredName() + "§7,",
                        "§7ou superior.",
                        "",
                        "§eClique para selecionar.")
                .click(event -> {

                    if (!profile.hasGroup(GroupType.PRO)) {
                        sound(MenuSound.ERROR);
                        return;
                    }

                    sound(MenuSound.PAGINATED);
                    new MapSelectorMenu(getPlayer(), arcade, RoomType.CASUAL, target, this).build();
                });
    }
}
