package br.lands.dev.engine.member.type.pvp.objects.stats.asset;

public enum LavaStatsAssets {

    EASY, MEDIUM, HARD, EXTREME,
    HIGH_TIME, WINSTREAK;

    public String id() {
        return name().toLowerCase();
    }
}
