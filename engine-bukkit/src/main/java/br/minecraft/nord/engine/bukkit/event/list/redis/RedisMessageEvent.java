package br.minecraft.nord.engine.bukkit.event.list.redis;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.bukkit.event.EventHandler;

@Getter
@AllArgsConstructor
public class RedisMessageEvent extends EventHandler {

    private final String channel, message;

    public JsonObject getJson() {
        return Engine.getParser().parse(message).getAsJsonObject();
    }
}
