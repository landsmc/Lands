package net.server.lands.engine.bukkit.menu.server.clan.objects.member;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.user.ClanUser;
import net.server.lands.engine.api.clan.metadata.user.role.ClanRole;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.server.clan.objects.member.manager.ClanUserManagerMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClanUsersMenu extends Menu {

    private final Clan clan;

    public ClanUsersMenu(Player player, Clan clan, Menu last) {
        super(player, "Membros - " + clan.getName(), last, 6, 21);

        this.clan = clan;
    }

    @Override
    public void handle() {
        clear();

        List<ClanUser> userList = new ArrayList<>(clan.getUserList());

        if (userList.isEmpty())
            addErrorButton("§cNão há usuários...");
        else {
            boolean isMember = clan.isUser(getPlayer().getUniqueId());

            buildPageItems(userList, 10, (user, slot) -> {
                Profile profile = Engine.getProfileData().of(user.getId(), false);

                if (profile == null) return;

                List<String> lore = new ArrayList<>(Arrays.asList(
                        "§7Cargo: " + user.getRole().getColoredName(),
                        "§7Entrou em: §f" + DateUtil.getSimpleDate(user.getJoinedAt()),
                        ""));

                if (isMember)
                    lore.add("§eClique para gerenciar.");

                addItem(slot, Item.of(Material.SKULL_ITEM, 3, (profile.isOnline() ? "§a" : "§c") + profile.getName(), lore)
                        .skullByBase64(profile.getSkin().getValue())
                        .click(event -> {

                            if (!clan.hasRole(getPlayer().getUniqueId(), ClanRole.INTEGRATOR)) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            sound(MenuSound.PAGINATED);
                            new ClanUserManagerMenu(getPlayer(), clan, user, this).handle();
                        }));
            });
        }

        if (isReturnable())
            addBackButton();
        else
            addCloseButton();

        display();
    }
}
