package br.lands.dev.engine.member.type.pvp.objects.stats;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.type.pvp.objects.stats.asset.LavaStatsAssets;

public class LavaStats extends ArcadeStats {

    public LavaStats() {
        super(ArcadeType.PVP_LAVA);

        JsonObject data = new JsonObject();

        for (LavaStatsAssets stats : LavaStatsAssets.values()) {
            data.addProperty(stats.id(), 0);
        }

        setData(data);
    }

    public void incrementLevel(LavaLevel level) {
    }

    @Getter
    @AllArgsConstructor
    public enum LavaLevel {

        EASY("Fácil", ChatColor.GREEN),
        MEDIUM("Médio", ChatColor.YELLOW),
        HARD("Difícil", ChatColor.RED),
        EXTREME("Extremo", ChatColor.DARK_RED);

        private final String name;
        private final ChatColor color;

        public String getColoredName() {
            return color + name;
        }

        public LavaLevel next() {
            return this != EXTREME ? values()[ordinal() + 1] : EASY;
        }
    }
}
