package net.server.lands.engine.profile.member.type.pvp.stats.asset;

public enum DefaultStatsAssets {
    KILLS, DEATHS, KILLSTREAK;

    public String id() {
        return name().toLowerCase();
    }
}
