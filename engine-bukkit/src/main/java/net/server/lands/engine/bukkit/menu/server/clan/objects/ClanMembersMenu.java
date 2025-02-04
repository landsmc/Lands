package net.server.lands.engine.bukkit.menu.server.clan.objects;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.user.ClanUser;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ClanMembersMenu extends Menu {

    private final Clan clan;

    public ClanMembersMenu(Player player, Clan clan, Menu last) {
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

            buildPageItems(userList, 10, (user, slot) -> {
                Profile profile = Engine.getProfileData().of(user.getId(), false);

                if (profile == null) return;

                addItem(slot, Item.of(Material.SKULL_ITEM, 3, user.getColoredName(),
                                "§7Função: " + user.getRole().getColoredName(),
                                "§7Entrou em: §f" + DateUtil.getSimpleDate(user.getJoinedAt()))
                        .skullByBase64(profile.getSkin().getValue()));
            });
        }

        if (isReturnable())
            addBackButton();
        else
            addCloseButton();

        display();
    }
}
