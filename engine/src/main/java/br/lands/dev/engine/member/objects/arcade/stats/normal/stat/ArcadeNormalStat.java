package br.lands.dev.engine.member.objects.arcade.stats.normal.stat;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ArcadeNormalStat {
    WINS, DEFEATS, MATCHES,
    WIN_STREAK, KILL_STREAK, HIGH_WIN_STREAK, HIGH_KILL_STREAK,
    KILLS, FINAL_KILLS, DEATHS, ASSISTS,

    WEEK_WINS, MONTH_WINS,
    WEEK_DEFEATS, MONTH_DEFEATS,
    WEEK_MATCHES, MONTH_MATCHES,
    WEEK_WIN_STREAK, MONTH_WIN_STREAK,
    WEEK_KILL_STREAK, MONTH_KILL_STREAK,
    WEEK_KILLS, MONTH_KILLS,
    WEEK_DEATHS, MONTH_DEATHS,
    WEEK_ASSISTS, MONTH_ASSISTS;

    public static List<String> ids() {
        return Arrays.stream(values()).map(ArcadeNormalStat::id).collect(Collectors.toList());
    }

    public static ArcadeNormalStat fromId(String id) {
        return Arrays.stream(values()).filter(stat -> stat.id().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public String id() {
        return name().toLowerCase();
    }
}