package net.server.lands.hub.menu.navigation.arcade.map;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.payload.ArcadePayload;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;
import java.util.UUID;

public class MapSelectorMenu extends Menu {

    private final User user, target;

    private final ArcadeType arcade;

    public MapSelectorMenu(Player player, ArcadeType arcade, User target, Menu last) {
        super(player, "Mapas - " + arcade.getFullName(), last, 5, 21);

        this.user = (User) User.of(player.getUniqueId());
        this.target = target;

        this.arcade = arcade;
    }

    @Override
    public void build() {
        clear();

        ArcadePayload payload = Engine.getArcadeData().fromType(arcade);

        if (payload == null)
            addErrorButton(22, "§cNão há jogos.");
        else {
            List<Map> mapList = payload.getMaps();

            if (mapList.isEmpty())
                addErrorButton(22, "§cNão há mapas.");
            else
                page(mapList, 10, (map, slot) -> add(slot, Item.of(Material.MAP, "§a" + map.getName(),
                                "§eClique para jogar.")
                        .flags(ItemFlag.values())
                        .click(event -> {
                            close();
                            sound(MenuSound.DONE);

                            Profile profile = user.getProfile();

                            // Se tiver duelo, enviar convite
                            if (target != null) {
                                Player player = target.getPlayer();

                                if (player == null) {
                                    profile.send(Constant.TARGET_NOT_FOUND);
                                    return;
                                }

                                getPlayer().performCommand(String.format("duel %s %s %s",
                                        player.getName(),
                                        arcade.name().toLowerCase(),
                                        map.getId()));

                            } else
                                profile.redirectTo(arcade, map);
                        })));
        }

        addBackButtons();

        show();
    }
}
