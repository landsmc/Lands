package net.server.lands.engine.profile.member.objects.arcade.stats;

import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

@Getter
@Setter
@RequiredArgsConstructor
public class ArcadeStats {

    private final ArcadeType arcade;

    private JsonObject data = new JsonObject();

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
