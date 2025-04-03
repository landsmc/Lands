package net.server.lands.engine.bukkit.service.menu.profile;

import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.service.menu.profile.friend.FriendMenu;
import net.server.lands.engine.bukkit.service.menu.profile.stats.StatsMenu;
import net.server.lands.engine.bukkit.service.menu.profile.toggle.ToggleMenu;
import net.server.lands.engine.bukkit.service.menu.server.skin.SkinMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ProfileMenu extends Menu {

    private final Profile profile;

    public ProfileMenu(Player player) {
        super(player, "Meus dados", 6);

        this.profile = Engine.getProfileController().of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        add(2, 5, Item.of(Material.SKULL_ITEM, 3, "§aInformações",
                        "§7Rank: " + profile.getGroup().getColoredName(),
                        "",
                        "§7Primeiro login: §f" + DateUtil.getSimpleDate(profile.getCreatedAt()),
                        "§7Último login: §f" + DateUtil.getSimpleDate(profile.getLastJoin()))
                .skullByBase64(profile.getSkin().getValue()));

        add(4, 3, Item.of(Material.ITEM_FRAME, "§aSkin",
                        "§7Veja informações da sua skin,",
                        "§7e acesse a biblioteca de skins.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new SkinMenu(getPlayer(), this).build();
                }));

        add(4, 4, Item.of(Material.PAPER, "§aEstatísticas",
                        "§7Veja o seu desempenho",
                        "§7nos modos de jogo.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new StatsMenu(getPlayer(), getPlayer().getUniqueId(), this).build();
                }));

        add(4, 5, Item.of(Material.DOUBLE_PLANT, "§aMedalhas",
                        "§7Veja as suas medalhas,",
                        "§7e selecione uma para usar.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    close();
                    sound(MenuSound.DONE);

                    new ProfileCommandProcessMessage(getPlayer().getUniqueId(), "medal", ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
                }));

        add(4, 6, Item.of(Material.DIODE, "§aPreferências",
                        "§7Customize a sua experiência",
                        "§7em nossos servidores.",
                        "",
                        "§eClique para editar.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new ToggleMenu(profile, this).build();
                }));

        add(4, 7, Item.of(Material.COOKIE, "§aAmigos",
                        "§7Veja os amigos que",
                        "§7você fez no servidor.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new FriendMenu(getPlayer(), this).build();
                }));

        show();
    }
}
