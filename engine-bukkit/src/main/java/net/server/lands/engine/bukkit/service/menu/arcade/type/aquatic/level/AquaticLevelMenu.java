package net.server.lands.engine.bukkit.service.menu.arcade.type.aquatic.level;

import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.member.objects.arcade.level.ArcadeLevel;
import net.server.lands.engine.profile.member.type.aquatic.AquaticMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class AquaticLevelMenu extends Menu {

    private final AquaticMember member;

    public AquaticLevelMenu(Player player, AquaticMember member, Menu last) {
        super(player, "Níveis do " + ServerType.AQUATIC.getName(), last, 4, 14);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        List<ArcadeType> arcades = ArcadeType.fromServer(ServerType.AQUATIC, false);

        if (arcades.isEmpty())
            addErrorButton(13, "§cNão há modos.");
        else {
            page(arcades, 10, (arcade, slot) -> {

                ArcadeLevel level = member.getLevel(arcade);

                int xp = level.getXp(), minXp = member.getMinXpLevel();

                String bar = "§8[" + Util.createProgressBar(ChatColor.GREEN, ChatColor.GRAY, "■", xp, minXp, 10) + "§8]";

                boolean selected = member.isLevelToShow(arcade);

                add(slot, Item.of(arcade.getIcon(), "§a" + arcade.getName(),
                                "§7Nível: " + member.getLevelId(arcade),
                                "§7Progresso:",
                                " " + bar + " §7(" + Util.formatNumber(xp) + "/" + Util.formatNumber(minXp) + ")",
                                "",
                                selected ? "§cSelecionado como padrão." : "§eClique para selecionar.")
                        .flags(ItemFlag.values())
                        .click(event -> {

                            if (selected) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            member.setLevelToShow(arcade);

                            sound(MenuSound.SUCCESS);
                            build();
                        }));
            });
        }

        addBackButtons();

        show();
    }
}
