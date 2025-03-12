package net.server.lands.engine.profile.member.objects.arcade.stats;

import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;

@Getter
@Setter
@RequiredArgsConstructor
public class ArcadeStats {

    private final ArcadeType arcade;

    private JsonObject data = new JsonObject();

    public ArcadeStats(ArcadeType arcade, JsonObject data) {
        this(arcade);

        this.data = data;
    }

    /* Data */
    public int getInt(String key) {
        return data.has(key) ? data.get(key).getAsInt() : 0;
    }

    public void setInt(String key, int value) {
        data.addProperty(key, value);
    }

    public String getString(String key) {
        return data.has(key) ? data.get(key).getAsString() : "";
    }

    public boolean getBoolean(String key) {
        return data.has(key) && data.get(key).getAsBoolean();
    }

    public double getDouble(String key) {
        return data.has(key) ? data.get(key).getAsDouble() : 0;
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
