package br.lands.dev.engine.member.objects.arcade.stats.normal;

import com.google.gson.JsonObject;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;

public class NormalStats extends ArcadeStats {

    public NormalStats(ArcadeType arcade) {
        super(arcade);

        JsonObject data = new JsonObject();

        ArcadeNormalStat.ids().forEach(id -> data.addProperty(id, 0));

        setData(data);
    }

    public void reset() {
        JsonObject data = new JsonObject();

        ArcadeNormalStat.ids().forEach(id -> data.addProperty(id, 0));

        setData(data);
    }
}
