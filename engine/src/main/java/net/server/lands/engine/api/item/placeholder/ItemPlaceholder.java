package net.server.lands.engine.api.item.placeholder;

import lombok.Getter;

@Getter
public class ItemPlaceholder {
    private final String key;
    private final Object value;

    public ItemPlaceholder(String key, Object value) {
        this.key = "{" + key.toLowerCase() + "}";
        this.value = value;
    }
}