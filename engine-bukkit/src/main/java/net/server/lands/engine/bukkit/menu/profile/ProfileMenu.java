package net.server.lands.engine.bukkit.menu.profile;

import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.server.skin.SkinMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ProfileMenu extends Menu {

    private final Profile profile;

    public ProfileMenu(Player player) {
        super(player, "Minha conta", 6);

        this.profile = Engine.getProfileController().of(player.getUniqueId());
    }

    @Override
    public void handle() {
        clear();

        addItem(13, Item.of(Material.SKULL_ITEM, 3, "§aSuas informações",
                        "§7Rank: " + profile.getGroup().getColoredName(),
                        "§7Primeiro login: §f" + DateUtil.getSimpleDate(profile.getCreatedAt()),
                        "§7Último login: §f" + DateUtil.getSimpleDate(profile.getLastJoin()))
                .skullByBase64(profile.getSkin().getValue()));

        addItem(29, Item.of(Material.ITEM_FRAME, "§aMinha skin",
                        "§7Veja informações da sua skin,",
                        "§7e acesse a biblioteca de skins.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new SkinMenu(getPlayer(), this).handle();
                }));

        addItem(30, Item.of(Material.PAPER, "§aSuas estatísticas",
                        "§7Veja o seu desempenho",
                        "§7nos modos de jogo.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                }));

        addItem(31, Item.of(Material.DOUBLE_PLANT, "§aMedalhas",
                "§7Veja as suas medalhas,",
                "§7e selecione uma para usar.",
                "",
                "§eClique para ver.")
                .click(event -> {
                    close();
                    sound(MenuSound.DONE);

                    new ProfileCommandProcessMessage(getPlayer().getUniqueId(), "medal", ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
                }));

        display();
    }
}
