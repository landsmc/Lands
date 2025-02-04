package net.server.lands.engine.proxy.listener.list.server;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.event.list.profile.ProfileUpdateFieldEvent;
import net.server.lands.engine.proxy.event.list.redis.RedisMessageEvent;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.Validator;
import redis.clients.jedis.Jedis;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.UUID;
import java.util.logging.Level;

import static net.server.lands.engine.util.list.ReflectionUtil.getField;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        String channel = event.getChannel();

        switch (channel.toLowerCase()) {
            case Constant.REDIS_CHANNEL_EXPIRATION: {
                String key = event.getMessage();

                if (key.toLowerCase().startsWith(Constant.REDIS_PROFILE_BACKUP_KEY)) {
                    UUID id = UUID.fromString(key.substring(Constant.REDIS_PROFILE_BACKUP_KEY.length()));

                    if (Validator.isValidUUID(id.toString()))
                        Engine.getService().runTaskAsync(() -> Engine.getProfileData().refreshData(id));
                }

                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_FIELD_UPDATE: {
                ProfileUpdateFieldMessage message = event.getRedisMessage(ProfileUpdateFieldMessage.class);

                if (message == null) {
                    Engine.getLogger().warning("[Redis] Canal: " + channel + " - Mensagem nula.");
                    return;
                }

                try {
                    Profile profile = message.getProfile();

                    Field field = getField(Profile.class, message.getField());

                    Object oldValue = field.get(profile),
                            newValue = Engine.getGson().fromJson(message.getValue(), field.getGenericType());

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
