package net.server.lands.engine.bukkit.menu.arcade.type.bedwars;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.arcade.type.bedwars.collectible.CollectibleMenu;
import net.server.lands.engine.bukkit.menu.arcade.type.bedwars.preference.PreferenceMenu;
import net.server.lands.engine.bukkit.menu.arcade.type.bedwars.quick.QuickBuyMenu;
import net.server.lands.engine.bukkit.menu.arcade.type.bedwars.stats.BedWarsStatsMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedShop;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.BedCollectible;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BedWarsMenu extends Menu {

    private final BedMember member;

    public BedWarsMenu(Player player) {
        super(player, "Menu do BedWars", 6);

        this.member = (BedMember) Engine.getMemberController().of(player.getUniqueId(), ServerType.BEDWARS);
    }

    @Override
    public void build() {
        clear();

        /* Se o membro for nulo, não carregar os dados */
        if (member == null)
            addErrorButton("§cNão foi possível carregar os seus dados...");
        else {

            add(10, Item.of(Material.BREWING_STAND_ITEM, "§aEditar " + BedShop.FAVORITE.getName().toLowerCase(),
                            "§7Altere o inventário",
                            "§7dos seus itens " + BedShop.FAVORITE.getName().toLowerCase() + ".",
                            "",
                            "§eClique para ver!")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new QuickBuyMenu(getPlayer(), member, this).build();
                    }));

            add(13, Item.of(Material.DIODE, "§aPreferências",
                            "§7Altere as preferências",
                            "§7nos modos.",
                            "",
                            "§eClique para ver!")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new PreferenceMenu(getPlayer(), member, this).build();
                    }));

            add(16, Item.of(Material.PAPER, "§aEstatísticas",
                            "§7Veja o seu desempenho",
                            "§7nas partidas.",
                            "",
                            "§eClique para ver!")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new BedWarsStatsMenu(getPlayer(), this).build();
                    }));

            // Carregar os colecionáveis
            handleCollectibles();
        }

        addCloseButton();

        show();
    }

    protected void handleCollectibles() {
        int initialSlot = 29;

        for (BedCollectibleType type : BedCollectibleType.values()) {
            List<String> lore = new ArrayList<>();

            BedCollectible chosen = member.getActiveCollectible(type);

            int collectibleCount = member.getCollectibleCount(type), itemCount = type.getItemCount();

            lore.addAll(Arrays.asList(
                    "§8" + collectibleCount + "/" + itemCount + " (" + Util.percentage(collectibleCount, itemCount) + "%)",
                    ""));

            lore.addAll(type.getLore());

            lore.addAll(Arrays.asList(
                    "",
                    "§7Escolhido: §a" + (chosen != null ? chosen.getName() : "Nenhuma"),
                    "",
                    "§eClique para ver!"));

            add(initialSlot, type.getIcon().clone()
                    .name("§a" + type.getName())
                    .flags(ItemFlag.values())
                    .lore(lore)
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new CollectibleMenu(getPlayer(), member, type, this).build();
                    }));

            initialSlot += 2;
        }
    }
}
