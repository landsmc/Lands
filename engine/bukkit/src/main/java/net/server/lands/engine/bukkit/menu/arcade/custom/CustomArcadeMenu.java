package net.server.lands.engine.bukkit.menu.arcade.custom;

import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.arcade.custom.builder.ArcadeBuilderMenu;
import net.server.lands.engine.server.enums.ServerFlag;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

@Setter
public class CustomArcadeMenu extends Menu {

    private ServerType server = ServerType.PROXY;

    public CustomArcadeMenu(Player player, Menu last) {
        super(player, "Selecionar modo", last, 4, 14);
    }

    @Override
    public void build() {
        clear();

        if (server.equals(ServerType.PROXY)) {
            List<ServerType> serverList = ServerType.list(server -> server.isArcade() && server.hasFlag(ServerFlag.CUSTOM_ROOM));

            if (serverList.isEmpty())
                addErrorButton("§cNão há servidores de jogos...");
            else {
                page(serverList, 10, (server, slot) -> {
                    add(slot, Item.of(Material.getMaterial(server.getIcon()), "§a" + server.getName(),
                                    "§eClique para selecionar!")
                            .flags(ItemFlag.values())
                            .click(event -> {
                                setServer(server);
                                sound(MenuSound.PAGINATED);

                                setTitle("Selecionar modo: " + server.getName());

                                build();
                            }));
                });
            }
        } else {
            List<ArcadeType> arcadeList = ArcadeType.fromServer(server);

            if (arcadeList.isEmpty())
                addErrorButton("§cNão há jogos disponíveis...");
            else {

                int slot = 10, last = slot;
                for (ArcadeType arcade : arcadeList) {

                    for (Slot slotType : arcade.getSlots()) {
                        add(slot, Item.of(Material.getMaterial(arcade.getIconId()),
                                        "§a" + server.getName() + " " + arcade.getName(),
                                        "§eClique para configurar.")
                                .amount(slotType.ordinal())
                                .click(event -> {
                                    sound(MenuSound.PAGINATED);
                                    new ArcadeBuilderMenu(getPlayer(), arcade, slotType, this).build();
                                }));

                        slot++;
                    }

                    if (slot == (last + 7)) {
                        slot += 2;
                        last = slot;
                    }
                }
            }
        }

        if (isReturnable())
            add(getTotalSlots() - 5, Item.of(Material.ARROW, "§aVoltar",
                            getLast() != null ? "§7Para " + (server.equals(ServerType.PROXY) ? getLast().getInitialTitle() : "Selecionar modo") : "")
                    .click(event -> {
                        if (getLast() == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        if (!server.equals(ServerType.PROXY)) {
                            setServer(ServerType.PROXY);
                            setTitle("Selecionar modo");

                            build();
                        } else
                            getLast().build();

                        sound(MenuSound.PAGINATED);
                    }), true);

        show();
    }
}
