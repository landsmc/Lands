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

            add(2, 5, Item.of(Material.ENCHANTMENT_TABLE, "§aPartículas",
                    "§7Use partículas divertidas.",
                    "",
                    "§eClique para saber mais."));

            add(2, 7, Item.of(Material.BONE, "§aPets",
                    "§7Use pets exclusivos.",
                    "",
                    "§eClique para saber mais."));

            add(4, 3, Item.of(Material.BREWING_STAND_ITEM, "§aArtefatos",
                    "§7Use artefatos exclusivos.",
                    "",
                    "§eClique para saber mais."));

            add(4, 5, Item.of(Material.PAPER, "§aMensagem de entrada",
                    "§7Use mensagens de entrada exclusivas.",
                    "",
                    "§eClique para saber mais."));

            add(4, 7, Item.of(Material.NAME_TAG, "§aTítulos",
                    "§7Use títulos exclusivos.",
                    "",
                    "§eClique para saber mais."));

        }

        addCloseButton();

        show();
    }
}
