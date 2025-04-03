package net.server.lands.engine.bukkit.service.menu.profile.stats;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;
import java.util.UUID;

public class StatsMenu extends Menu {

    private final UUID target;

    public StatsMenu(Player player, UUID target, Menu last) {
        super(player, "Estatísticas", last, 4, 14);

        this.target = target;
    }

    @Override
    public void build() {
        clear();

        List<ServerType> serverList = ServerType.list(ServerType::isShown);

        if (serverList.isEmpty())
            addErrorButton(13, "§cNão há servidores.");
        else {

            page(serverList, 10, (server, slot) -> {

                add(slot, Item.of(Material.matchMaterial(server.getIcon()), "§a" + server.getName(),
                                "§eClique para ver mais.")
                        .flags(ItemFlag.values())
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new StatsViewMenu(getPlayer(), target, server, this).build();
                        }));
            });
        }

        addBackButtons();

        show();
    }
}
