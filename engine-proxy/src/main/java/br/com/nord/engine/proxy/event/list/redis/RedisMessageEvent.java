package br.com.nord.engine.proxy.event.list.redis;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import br.com.nord.engine.Engine;
import br.com.nord.engine.proxy.event.EventHandler;

@Getter
@AllArgsConstructor
public class RedisMessageEvent extends EventHandler {

    private final String channel, message;

    public JsonObject getJson() {
        return Engine.getParser().parse(message).getAsJsonObject();
    }
}
