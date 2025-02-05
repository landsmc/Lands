package net.server.lands.engine.bukkit.menu.server.clan.objects.member.manager;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.user.ClanUser;
import net.server.lands.engine.api.clan.metadata.user.role.ClanRole;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ClanUserManagerMenu extends Menu {

    private final Profile manager;

    private final Clan clan;
    private final ClanUser user;

    public ClanUserManagerMenu(Player player, Clan clan, ClanUser user, Menu last) {
        super(player, "Membro - " + user.getName(), last, 6);

        this.manager = Engine.getProfileController().of(player.getUniqueId());

        this.clan = clan;
        this.user = user;
    }

    @Override
    public void handle() {
        clear();

        Profile profile = user.getProfile();

        if (profile == null)
            addErrorButton("§cNão foi possível carregar o perfíl...");
        else {
            addItem(13, Item.of(Material.SKULL_ITEM, 3, "§aInformações",
                            "§7Usuário: §f" + user.getName(),
                            "§7Cargo: " + user.getRole().getColoredName(),
                            "",
                            "§7Entrou em: §f" + DateUtil.getSimpleDate(user.getJoinedAt()))
                    .skullByBase64(profile.getSkin().getValue()));

            addItem(29, buildModifyOffice());

            addItem(31, Item.of(Material.BARRIER, "§cExpulsar",
                            "§eClique para expulsar.")
                    .click(event -> {

                        if (clan.isAuthor(user.getId())) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        if (clan.hasRole(user.getId(), ClanRole.ADMIN) && !clan.isAuthor(manager.getId())) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        sound(MenuSound.DONE);

                        new ProfileCommandProcessMessage(manager.getId(),
                                "clan expulsar " + user.getName(),
                                ProfileCommandProcessMessage.CommandServerType.PROXY).submit();

                        if (isReturnable())
                            getLast().handle();
                        else
                            close();
                    }));
        }

        if (isReturnable())
            addBackButton();
        else
            addCloseButton();

        display();
    }

    protected Item buildModifyOffice() {
        Profile profile = user.getProfile();

        ClanUser clickerUser = clan.getUser(manager.getId());

        return Item.of(Material.BREWING_STAND_ITEM, "§aModificar cargo",
                        "§7Promova, ou rebaixe o usuário",
                        "§7na hierarquia do clã.",
                        "",
                        "§7Cargo atual: " + user.getRole().getColoredName(),
                        "",
                        "§bClique esquerdo para promover.",
                        "§bClique direito para rebaixar.")
                .click(event -> {

                    if (event.isLeftClick()) {
                        if (user.getRole().equals(ClanRole.ADMIN)) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        clan.setRole(manager, profile, user.getRole().next());

                        sound(MenuSound.DONE);
                        handle();
                    } else if (event.isRightClick()) {
                        if (clan.isAuthor(user.getId()) || user.getRole().equals(ClanRole.DEFAULT) || clickerUser.getRole().ordinal() <= user.getRole().ordinal()) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        clan.setRole(manager, profile, user.getRole().previous());

                        sound(MenuSound.DONE);
                        handle();
                    }
                });
    }
}
