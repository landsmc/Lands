package br.lands.dev.hub.menu.navigation.room;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.route.Route;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.host.Host;
import br.lands.dev.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import redis.clients.jedis.Jedis;

public class RoomSelectorMenu extends Menu {

    public RoomSelectorMenu(Player player) {
        super(player, "Selecionar sala", 3);
    }

    @Override
    public void build() {
        clear();

        User user = (User) User.of(getPlayer().getUniqueId());
        if (user == null) return;

        Host userHost = user.getHost();
        if (userHost == null) return;

        int slot = 10;
        int last = slot;
        for (Host host : Hub.getHostService().getHostList()) {
            add(slot, Item.of(Material.STAINED_GLASS_PANE, (host.getId() == userHost.getId() ? 14 : 5), "§eLobby #" + host.getId())
                    .click(event -> {
                        if (userHost.getId() == host.getId()) {
                            getPlayer().sendMessage("§cVoce já está conectado nesta sala.");
                            sound(MenuSound.ERROR);
                            return;
                        }

                        Hub.getHostService().connect(user, null);
                    }));
        }

//        add(2, 2, Item.of(Material.STAINED_GLASS_PANE, 14, "§eLobby #1",
//                        "",
//                "§cVocê está aqui.")
//                .click(event -> sound(MenuSound.ERROR)));

        show();
    }
}
