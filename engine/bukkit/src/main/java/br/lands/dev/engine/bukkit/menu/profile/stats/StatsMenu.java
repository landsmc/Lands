package br.lands.dev.engine.bukkit.menu.profile.stats;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.server.enums.ServerType;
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
