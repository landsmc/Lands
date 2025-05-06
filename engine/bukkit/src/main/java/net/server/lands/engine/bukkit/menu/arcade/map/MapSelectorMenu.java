package net.server.lands.engine.bukkit.menu.arcade.map;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.payload.ArcadePayload;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class MapSelectorMenu extends Menu {

    private final UserModel user, target;

    private final ArcadeType arcade;

    private final RoomType type;

    public MapSelectorMenu(Player player, ArcadeType arcade, RoomType type, UserModel target, Menu last) {
        super(player, "Mapas - %s %s".formatted(arcade.getServer().getName(), arcade.getName()), last, 5, 21);

        this.user = UserModel.of(player.getUniqueId());
        this.target = target;

        this.arcade = arcade;
        this.type = type;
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

                            } else {
                                profile.redirectTo(arcade, type, map);
                            }
                        })));
        }

        addBackButtons();

        show();
    }
}
