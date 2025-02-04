package net.server.lands.engine.bukkit.menu.server.clan;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ClanMenu extends Menu {

    private final Profile profile;
    private final Clan clan;

    public ClanMenu(Player player, Clan clan) {
        super(player, "Clã - " + clan.getName(), 4);

        this.profile = Engine.getProfileController().of(player.getUniqueId());
        this.clan = clan;
    }

    @Override
    public void handle() {
        clear();

        addItem(13, Item.of(Material.ITEM_FRAME, "§aInformações",
                "",
                "§fNome: §7" + clan.getName(),
                "§fTag: " + clan.getTagDisplay(),
                "",
                "§fMembros: §7" + clan.getUsers().size() + "/" + clan.getMaxSlots(),
                "§fPoder: §5" + Util.formatNumber(clan.getPower()),
                "",
                "§fCriado em: §7" + DateUtil.getSimpleDate(clan.getCreatedAt()),
                ""));

        display();
    }
}
