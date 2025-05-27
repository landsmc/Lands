package br.lands.dev.engine.member.type.pvp.objects.stats.asset;

public enum DefaultStatsAssets {
    KILLS, DEATHS, KILLSTREAK;

    public String id() {
        return name().toLowerCase();
    }
}
