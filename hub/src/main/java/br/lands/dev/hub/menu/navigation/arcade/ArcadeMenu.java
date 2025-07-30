package br.lands.dev.hub.menu.navigation.arcade;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.menu.arcade.edit.ArcadeEditMenu;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.bukkit.menu.arcade.map.MapSelectorMenu;
import br.lands.dev.hub.user.User;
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

                add(3, column, buildMapSelector(user.getAccount(), arcade));

                column += 2;
            }

        } else {
            add(2, 5, buildArcade(arcade));
            add(3, 5, buildMapSelector(user.getAccount(), arcade));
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

                    Account account = user.getAccount();

                    // Se tiver duelo, enviar convite
                    if (target != null) {
                        Player player = target.getPlayer();

                        if (player == null) {
                            account.send(Constant.TARGET_NOT_FOUND);
                            return;
                        }

                        getPlayer().performCommand(String.format("duel %s %s",
                                player.getName(),
                                arcade.name().toLowerCase()));
                    } else
                        account.redirectTo(arcade);
                });
    }

    protected Item buildMapSelector(Account account, ArcadeType arcade) {
        Slot slot = arcade.getSlot();

        return Item.of(Material.EMPTY_MAP, "§aSelecionar mapa (" + slot.getTag() + ")",
                        "§7Disponível apenas",
                        "§7para jogadores " + GroupType.APEX.getColoredName() + "§7,",
                        "§7ou superior.",
                        "",
                        "§eClique para selecionar.")
                .click(event -> {

                    if (!account.hasGroup(GroupType.APEX)) {
                        sound(MenuSound.ERROR);
                        return;
                    }

                    sound(MenuSound.PAGINATED);
                    new MapSelectorMenu(getPlayer(), arcade, RoomType.CASUAL, target, this).build();
                });
    }
}
