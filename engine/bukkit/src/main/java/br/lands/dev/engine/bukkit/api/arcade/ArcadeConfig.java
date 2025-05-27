package br.lands.dev.engine.bukkit.api.arcade;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.payload.ArcadePayload;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class ArcadeConfig {

    private final UUID creator;

    private final ArcadeType arcade;
    private final Slot slot;

    private final List<Map> maps = new ArrayList<>();

    private final java.util.Map<String, Object> properties = new HashMap<>();

    public ArcadePayload getPayload() {
        return Engine.getArcadeData().fromType(arcade);
    }

    public boolean isSelected(Map map) {
        return this.maps.stream().anyMatch(search -> search.getId() == map.getId() && search.getName().equalsIgnoreCase(map.getName()));
    }

    public Object getProperty(String key) {
        return properties.get(key.toLowerCase());
    }

    public Object getProperty(String key, Object defaultValue) {
        return properties.getOrDefault(key.toLowerCase(), defaultValue);
    }

    public void setProperty(String key, Object value) {
        properties.put(key.toLowerCase(), value);
    }
}
