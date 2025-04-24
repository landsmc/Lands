package net.server.lands.engine.bukkit.menu.arcade.type.bedwars.stats;

import lombok.Setter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.profile.ProfileType;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.stats.BedStats;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BedWarsStatsMenu extends Menu {

    private final BedMember member;

    @Setter
    private RoomType type = RoomType.CASUAL;

    public BedWarsStatsMenu(Player player, Menu last) {
        super(player, "Estatísticas: Bed Wars", last, 6);

        this.member = (BedMember) Engine.getMemberController().of(player.getUniqueId(), ServerType.BEDWARS);
    }

    @Override
    public void build() {
        clear();

        List<String> totalLore = new ArrayList<>(Arrays.asList(
                "§7" + (type.equals(RoomType.CASUAL) ? "Seu nível: " + member.getLevelId() : "Rank: " + member.getElo().getFullName()),
                "§7XP: §a" + Util.formatNumber(member.isProfile(ProfileType.NORMAL) ? member.getInfoLevelXp() : member.getEloXp()),
                ""
        ));

        totalLore.addAll(getInfoLore(member.getTotalMatches(), member.getTotalBedDestruction(), member.getTotalFinalKills(),
                member.getTotalKills(), member.getTotalAssists(), member.getTotalWins(), member.getTotalDefeats(), member.getTotalWinstreak(),
                member.getTotalHighWinstreak()));

        add(4, Item.of(Material.PAPER, "§aGeral", totalLore));

        int normalSlot = 10, versusSlot = 28;
        for (ArcadeType arcade : ArcadeType.fromServer(ServerType.BEDWARS)) {
            int id = arcade.getSlots().get(0).ordinal();

            if (!arcade.name().contains("VERSUS")) {
                BedStats stats = member.getStats(arcade, type);

                add(normalSlot, Item.of(Material.BED, "§a" + arcade.getName(), getInfoLore(stats))
                        .amount(id));

                normalSlot += 2;
            } else {
                BedStats stats = member.getStats(arcade, RoomType.CASUAL);

                add(versusSlot, Item.of(Material.BED, "§a" + arcade.getName(), getInfoLore(stats))
                        .amount(id));

                versusSlot += 2;
            }
        }

        List<String> filterLore = new ArrayList<>(Collections.singletonList(""));

        for (RoomType type : RoomType.values()) {
            if (type.equals(RoomType.CUSTOM)) continue;

            filterLore.add((this.type.equals(type) ? "§a" + Constant.ARROW_ALT_SYMBOL + " " : "§7") + type.getName());
        }

        filterLore.addAll(Arrays.asList(
                "",
                "§eClique para alternar!"
        ));

        add(getTotalSlots() - 4, Item.of(Material.BREWING_STAND_ITEM, "§bFiltrando por:", filterLore)
                .click(event -> {
                    setType(type.equals(RoomType.CASUAL) ? RoomType.COMPETITIVE : RoomType.CASUAL);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        if (isReturnable())
            addBackButton();

        show();
    }

    protected List<String> getInfoLore(BedStats stats) {
        return getInfoLore(stats.getMatches(), stats.getBedDestruction(), stats.getFinalKills(),
                stats.getKills(), stats.getAssists(), stats.getWins(), stats.getDefeats(),
                stats.getWinStreak(), stats.getHighWinStreak());
    }

    protected List<String> getInfoLore(int matches, int bedDestruction, int finalKills, int kills, int assists, int wins, int defeats, int winStreak, int highWinStreak) {
        return Arrays.asList(
                "§7Partidas jogadas: §a" + Util.formatNumber(matches),
                "",
                "§7Camas quebradas: §a" + Util.formatNumber(bedDestruction),
                "§7Kills finais: §a" + Util.formatNumber(finalKills),
                "",
                "§7Kills: §a" + Util.formatNumber(kills),
                "§7Assistências: §a" + Util.formatNumber(assists),
                "",
                "§7Vitórias: §a" + Util.formatNumber(wins),
                "§7Derrotas: §a" + Util.formatNumber(defeats),
                "",
                "§7Winstreak: §a" + Util.formatNumber(winStreak),
                "§7Maior Winstreak: §a" + Util.formatNumber(highWinStreak)
        );
    }
}
