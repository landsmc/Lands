package net.server.lands.hub.menu.collectible;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.profile.member.type.hub.HubMember;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class CollectibleMenu extends Menu {

    private HubMember member;

    public CollectibleMenu(Player player) {
        super(player, "Colecionáveis", 6);

        User user = (User) User.of(player.getUniqueId());

        if (user != null)
            this.member = user.getMember();
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton("§cOs seus dados não foram carregados.");
        else {

            add(2, 3, Item.of(Material.GOLD_HELMET, "§aChapéus",
                    "§7Use chapéus exclusivos.",
                    "",
                    "§eClique para saber mais."));

        }

        addCloseButton();

        show();
    }
}
