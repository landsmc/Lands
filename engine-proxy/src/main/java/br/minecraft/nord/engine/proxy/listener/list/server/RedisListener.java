package br.minecraft.nord.engine.proxy.listener.list.server;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.proxy.event.list.profile.ProfileUpdateFieldEvent;
import br.minecraft.nord.engine.proxy.event.list.redis.RedisMessageEvent;

import java.lang.reflect.Field;
import java.util.logging.Level;

import static br.minecraft.nord.engine.util.list.ReflectionUtil.getField;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        String channel = event.getChannel();

        JsonObject json = event.getJson();

        Gson gson = Engine.getGson();

        switch (channel.toLowerCase()) {
            case Constant.REDIS_CHANNEL_PROFILE_FIELD_UPDATE: {
                ProfileUpdateFieldMessage message = gson.fromJson(json, ProfileUpdateFieldMessage.class);

                if (message == null) {
                    Engine.getLogger().warning("[Redis] Canal: " + channel + " - Mensagem nula.");
                    return;
                }

                try {
                    Profile profile = message.getProfile();

                    Field field = getField(Profile.class, message.getField());

                    Object oldValue = field.get(profile),
                            newValue = gson.fromJson(message.getValue(), field.getGenericType());

                    field.setAccessible(true);
                    field.set(profile, newValue);

                    new ProfileUpdateFieldEvent(profile, field, oldValue, newValue).call();
                } catch (Exception e) {
                    Engine.getLogger().log(Level.SEVERE, "[Redis] Erro ao realizar atualização de perfíl.", e);
                }

                break;
            }
        }
    }
}
