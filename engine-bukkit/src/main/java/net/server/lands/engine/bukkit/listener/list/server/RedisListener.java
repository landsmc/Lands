package net.server.lands.engine.bukkit.listener.list.server;

import com.google.gson.JsonObject;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.tag.ProfileTagChangeMessage;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileGroupChangeEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.bukkit.event.list.redis.RedisMessageEvent;
import net.server.lands.engine.profile.Profile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        String channel = event.getChannel();

        JsonObject json = event.getJson();

        switch (channel.toLowerCase()) {
            case Constant.REDIS_CHANNEL_PROFILE_TAG_CHANGE: {
                ProfileTagChangeMessage message = Engine.getGson().fromJson(json, ProfileTagChangeMessage.class);

                if (message == null) return;

                Profile profile = Engine.getProfileController().of(message.getId());

                if (profile == null) return;

                new ProfileTagChangeEvent(profile, message.getOldTag(), message.getTag()).call();
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_GROUP_CHANGE: {
                ProfileGroupChangeMessage message = Engine.getGson().fromJson(json, ProfileGroupChangeMessage.class);

                if (message == null) return;

                Profile profile = Engine.getProfileController().of(message.getId());

                if (profile == null) return;

                new ProfileGroupChangeEvent(profile, message.getChange(), message.getGroup()).call();
                break;
            }
        }
    }
}
