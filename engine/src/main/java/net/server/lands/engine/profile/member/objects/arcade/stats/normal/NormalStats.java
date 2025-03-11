package net.server.lands.engine.profile.member.objects.arcade.stats.normal;

import com.google.gson.JsonObject;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;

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

    public int getInt(ArcadeNormalStat stat) {
        return getInt(stat.id());
    }

    public void setInt(ArcadeNormalStat stat, int value) {
        getData().addProperty(stat.id(), value);
    }

    public void addInt(ArcadeNormalStat stat, int value) {
        getData().addProperty(stat.id(), getInt(stat) + value);
    }

    public void removeInt(ArcadeNormalStat stat, int value) {
        getData().addProperty(stat.id(), getInt(stat) - value);
    }
}
