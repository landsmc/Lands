package net.minecraft.nord.pylon.bukkit.event.list.redis;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.bukkit.event.EventHandler;

@Getter
@AllArgsConstructor
public class RedisMessageEvent extends EventHandler {

    private final String channel, message;

    public JsonObject getJson() {
        return Pylon.getParser().parse(message).getAsJsonObject();
    }
}
