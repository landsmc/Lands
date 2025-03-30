package net.server.lands.engine.api.item.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ItemTag {

    private final String key;
    private final Object value;
}
