package net.server.lands.engine.bukkit.menu.server.clan;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.server.clan.objects.member.ClanUsersMenu;
import net.server.lands.engine.bukkit.menu.server.clan.objects.tag.ClanTagMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ClanMenu extends Menu {

    private final Profile profile;
    private final Clan clan;

    public ClanMenu(Player player, Clan clan) {
        super(player, "Clã - " + clan.getName(), 6);

        this.profile = Engine.getProfileController().of(player.getUniqueId());
        this.clan = clan;
    }

    @Override
    public void handle() {
        clear();

        boolean isAuthor = clan.isAuthor(profile.getId()), isMember = clan.isUser(profile.getId());

        addItem(13, Item.of(Material.ITEM_FRAME, "§aInformações",
                "§7Nome: §f" + clan.getName(),
                "§7Tag: " + clan.getTagDisplay(),
                "§7Poder: §d" + Constant.STAR_SYMBOL + Util.formatNumber(clan.getPower()),
                "",
                "§7Membros: §7" + clan.getUsers().size() + "/" + clan.getMaxSlots(),
                " §7Online: §a" + Util.formatNumber(clan.getOnlineUsers().size()),
                "",
                "§7Criado em: §7" + DateUtil.getSimpleDate(clan.getCreatedAt())));

        addItem(29, Item.of(Material.SKULL_ITEM, 3, "§aMembros",
                        "§7Veja a lista de membros",
                        "§7do clã.",
                        "",
                        "§eClique para ver.")
                .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmM2YWQ3MzE0OTg3OTY2MDlmZjA1ZDhjNmQ0OWE2ZGQ2ZTQyZjZkNTNjY2FkMDQxMWI3MmU2Y2IxODNmZmFkYiJ9fX0=")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new ClanUsersMenu(getPlayer(), clan, this).handle();
                }));

        if (isMember) {

            if (isAuthor)
                addItem(31, Item.of(Material.NAME_TAG, "§aTag do clã",
                                "§7Gerencie e visualize a tag",
                                "§7do seu clã.",
                                "",
                                "§eClique para ver.")
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new ClanTagMenu(getPlayer(), clan, this).handle();
                        }));

            addItem(isAuthor ? 33 : 31, Item.of(Material.BARRIER, isAuthor ? "§cApagar clã" : "§cSair do clã",
                            "",
                            "§eClique para " + (isAuthor ? "apagar" : "sair") + ".")
                    .click(event -> {
                        close();
                        sound(MenuSound.DONE);

                        new ProfileCommandProcessMessage(
                                profile.getId(),
                                "clan " + (isAuthor ? "apagar" : "sair"),
                                ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
                    }));
        }

        addCloseButton();

        display();
    }
}
