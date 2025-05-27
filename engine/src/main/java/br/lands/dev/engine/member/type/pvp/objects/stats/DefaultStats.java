package br.lands.dev.engine.member.type.pvp.objects.stats;

import com.google.gson.JsonObject;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.type.pvp.objects.stats.asset.DefaultStatsAssets;

public class DefaultStats extends ArcadeStats {

    public DefaultStats(ArcadeType type) {
        super(type);

        JsonObject data = new JsonObject();

        for (DefaultStatsAssets stats : DefaultStatsAssets.values()) {
            data.addProperty(stats.name().toLowerCase(), 0);
        }

        setData(data);
    }
}
