package net.server.lands.engine.profile.member.type.pvp.objects.stats;

import com.google.gson.JsonObject;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.type.pvp.objects.stats.asset.DefaultStatsAssets;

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
