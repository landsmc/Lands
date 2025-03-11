package net.server.lands.engine.profile.member.objects.arcade.stats;

import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.level.LevelApi;

@Getter
@Setter
@RequiredArgsConstructor
public class ArcadeStats {

    private final ArcadeType arcade;

    private JsonObject data = new JsonObject();

    private int xp, level;

    /* Xp and Level */
    public void addXp(int xp) {
        if (xp > 0)
            setXp(getXp() + xp);
    }

    public void removeXp(int xp) {
        if (xp > 0 && getXp() >= xp)
            setXp(getXp() - xp);
    }

    public void addLevel() {
        level++;
    }

    public String getLevelId() {
        return getLevelId(level);
    }

    public String getLevelId(int level) {
        return LevelApi.getDefaultLevelColor(level);
    }

    /* Data */

    public int getInt(String key) {
        return data.has(key) ? data.get(key).getAsInt() : 0;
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
}
