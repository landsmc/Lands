package net.server.lands.engine.bukkit.service.menu.profile.stats;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.pvp.objects.stats.asset.DefaultStatsAssets;
import net.server.lands.engine.profile.member.type.pvp.objects.stats.asset.LavaStatsAssets;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.list.TimeUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.*;

import static net.server.lands.engine.util.Util.formatNumber;

public class StatsViewMenu extends Menu {

    private final ServerType server;

    private final Member member;

    public StatsViewMenu(Player player, UUID target, ServerType server, Menu last) {
        super(player, "Estatísticas: " + server.getName(), last, 4, 14);

        this.server = server;

        this.member = Engine.getMemberController().of(target, server);
    }

    @Override
    public void build() {
        clear();

        if (server.isArcade()) {
            List<ArcadeType> arcadeList = ArcadeType.fromServer(server);

            if (arcadeList.isEmpty())
                addErrorButton(13, "§cNão há modos.");
            else {
                page(arcadeList, 10, (arcade, slot) -> add(slot, getStatisticInfo(arcade)));
            }
        }

        addBackButtons();

        show();
    }

    public Item getStatisticInfo(ArcadeType arcade) {
        ServerType server = arcade.getServer();

        Item item = Item.of(arcade.getIcon(), "§a" + (arcade.hasFlag(ArcadeFlag.NON_FULL_NAME) ? arcade.getName() : arcade.getFullName()))
                .flags(ItemFlag.values());

        if (arcade.getSlot() != Slot.NONE)
            item.amount(arcade.getSlot().ordinal());

        List<String> lore = new ArrayList<>(Collections.singletonList(""));

        ArcadeStats stats = member.getStats(arcade);

        if (server.equals(ServerType.PVP)) {
            switch (arcade) {
                case PVP_ARENA:
                case PVP_FPS: {
                    lore.addAll(Arrays.asList(
                            "§7Kills: §a" + formatNumber(stats.getInt(DefaultStatsAssets.KILLS.id())),
                            "§7Deaths: §c" + formatNumber(stats.getInt(DefaultStatsAssets.DEATHS.id())),
                            "§7Killstreak: §c" + formatNumber(stats.getInt(DefaultStatsAssets.KILLSTREAK.id()))
                    ));

                    break;
                }

                case PVP_LAVA: {
                    lore.addAll(Arrays.asList(
                            "§7Fácil: §a" + formatNumber(stats.getInt(LavaStatsAssets.EASY.id())),
                            "§7Médio: §e" + formatNumber(stats.getInt(LavaStatsAssets.MEDIUM.id())),
                            "§7Difícil: §c" + formatNumber(stats.getInt(LavaStatsAssets.HARD.id())),
                            "§7Extremo: §4" + formatNumber(stats.getInt(LavaStatsAssets.EXTREME.id())),
                            "",
                            "§7Maior tempo: §a" + TimeUtil.formatTime(stats.getInt(LavaStatsAssets.HIGH_TIME.id()))
                    ));
                    break;
                }
            }
        } else {
            lore.addAll(Arrays.asList(
                    "§7Vitórias: §a" + formatNumber(stats.getInt(ArcadeNormalStat.WINS)),
                    "§7Derrotas: §c" + formatNumber(stats.getInt(ArcadeNormalStat.DEFEATS)),
                    "§7Total de partidas: §e" + formatNumber(stats.getInt(ArcadeNormalStat.MATCHES)),
                    "",
                    "§7Winstreak: §f" + formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)),
                    "§7Maior winstreak: §f" + formatNumber(stats.getInt(ArcadeNormalStat.HIGH_WIN_STREAK)),
                    "",
                    "§7Kills: §f" + formatNumber(stats.getInt(ArcadeNormalStat.KILLS)),
                    "§7Deaths: §f" + formatNumber(stats.getInt(ArcadeNormalStat.DEATHS)),
                    "§7Assistências: §f" + formatNumber(stats.getInt(ArcadeNormalStat.ASSISTS))
            ));
        }

        item.lore(lore);

        return item;
    }
}
