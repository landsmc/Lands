package net.server.lands.engine.profile.member.type.pvp.objects.stats.asset;

public enum DefaultStatsAssets {
    KILLS, DEATHS, KILLSTREAK;

    public String id() {
        return name().toLowerCase();
    }
}
