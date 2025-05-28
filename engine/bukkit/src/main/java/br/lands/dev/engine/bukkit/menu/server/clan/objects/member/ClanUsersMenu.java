package br.lands.dev.engine.bukkit.menu.server.clan.objects.member;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.api.clan.metadata.user.ClanUser;
import br.lands.dev.engine.api.clan.metadata.user.role.ClanRole;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.menu.server.clan.objects.member.manager.ClanUserManagerMenu;
import br.lands.dev.engine.util.list.DateUtil;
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
    public void build() {
        clear();

        List<ClanUser> userList = new ArrayList<>(clan.getUserList());

        if (userList.isEmpty())
            addErrorButton("§cNão há usuários...");
        else {
            boolean isMember = clan.isUser(getPlayer().getUniqueId());

            page(userList, 10, (user, slot) -> {
                Account account = Engine.getAccountData().of(user.getId(), false);

                if (account == null) return;

                List<String> lore = new ArrayList<>(Arrays.asList(
                        "§7Cargo: " + user.getRole().getColoredName(),
                        "§7Entrou em: §f" + DateUtil.getSimpleDate(user.getJoinedAt()),
                        ""));

                if (isMember)
                    lore.add("§eClique para gerenciar.");

                add(slot, Item.of(Material.SKULL_ITEM, 3, (account.isOnline() ? "§a" : "§c") + account.getName(), lore)
                        .skullByBase64(account.getSkin().getValue())
                        .click(event -> {

                            if (!clan.hasRole(getPlayer().getUniqueId(), ClanRole.INTEGRATOR)) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            sound(MenuSound.PAGINATED);
                            new ClanUserManagerMenu(getPlayer(), clan, user, this).build();
                        }));
            });
        }

        if (isReturnable())
            addBackButton();
        else
            addCloseButton();

        show();
    }
}
