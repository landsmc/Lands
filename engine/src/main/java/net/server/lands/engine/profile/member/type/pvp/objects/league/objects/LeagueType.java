package net.server.lands.engine.profile.member.type.pvp.objects.league.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum LeagueType {

    NONE("Unranked", "-", ChatColor.WHITE, 0),
    BRONZE("Bronze", "⍟", ChatColor.GOLD, 2000),
    SILVER("Silver", "✱", ChatColor.GRAY, 8000),
    GOLD("Gold", "☳", ChatColor.YELLOW, 17000),
    PLATINUM("Platinum", "⚍", ChatColor.DARK_AQUA, 29000),
    DIAMOND("Diamond", "✹", ChatColor.AQUA, 40000),
    CHAMPION("Champion", "★", ChatColor.DARK_PURPLE, 62000),
    GRAND_CHAMPION("Grand Champion", "❃", ChatColor.RED, 80000);

    private final String name, symbol;

    private final ChatColor color;

    private final int baseXp;

    public static LeagueType from(String name) {
        return Arrays.stream(values())
                .filter(league -> league.name().equalsIgnoreCase(name) || league.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static LeagueType getLeagueByXP(int xp) {
        LeagueType currentLeague = LeagueType.NONE;

        for (LeagueType league : LeagueType.values()) {
            if (xp >= league.getBaseXp()) {
                currentLeague = league;
            } else {
                break;
            }
        }
        return currentLeague;
    }

    public static LeagueDivision getDivision(LeagueType league, int xp) {
        // Ligas sem hierarquia
        if (league == LeagueType.NONE || league == LeagueType.CHAMPION || league == LeagueType.GRAND_CHAMPION)
            return LeagueDivision.NONE;

        int leagueStartXP = league.getBaseXp();

        int nextLeagueXP = Arrays.stream(LeagueType.values())
                .filter(l -> l.getBaseXp() > leagueStartXP)
                .mapToInt(LeagueType::getBaseXp)
                .min()
                .orElse(Integer.MAX_VALUE); // XP mínimo da próxima liga

        int interval = (nextLeagueXP - leagueStartXP) / 3; // Divide em III, II, I

        if (xp < leagueStartXP + interval) {
            return LeagueDivision.THREE; // III
        } else if (xp < leagueStartXP + (2 * interval)) {
            return LeagueDivision.TWO; // II
        } else {
            return LeagueDivision.ONE; // I
        }
    }

    public static boolean hasNextDivision(LeagueType old, LeagueDivision lastDivision, int xp) {
        LeagueDivision division = getDivision(old, xp);
        return division.ordinal() < lastDivision.ordinal();
    }

    public static LeagueDivision getNextDivision(LeagueType old, LeagueDivision lastDivision, int xp) {
        if (!hasNextDivision(old, lastDivision, xp)) return null;

        return getDivision(old, xp);
    }

    public static boolean hasNextLeague(LeagueType old, int xp) {
        LeagueType newLeague = getLeagueByXP(xp);
        return newLeague.ordinal() > old.ordinal(); // Se a nova liga for maior que a antiga, significa que subiu
    }

    public static LeagueType getNextLeague(LeagueType old, int xp) {
        if (!hasNextLeague(old, xp)) return null;

        return getLeagueByXP(xp);
    }

    public String getColoredName() {
        return color + name;
    }

    public String getColoredSymbol() {
        return color + symbol;
    }

    public String getFullName() {
        return getColoredSymbol() + " " + name;
    }
}
