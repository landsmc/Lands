package net.minecraft.nord.pylon.bukkit.listener.list.server;

import com.google.gson.JsonObject;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.minecraft.nord.pylon.backend.database.type.redis.message.list.profile.tag.ProfileTagChangeMessage;
import net.minecraft.nord.pylon.bukkit.event.list.profile.objects.ProfileGroupChangeEvent;
import net.minecraft.nord.pylon.bukkit.event.list.profile.objects.ProfileTagChangeEvent;
import net.minecraft.nord.pylon.bukkit.event.list.redis.RedisMessageEvent;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.group.Group;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        String channel = event.getChannel();

        JsonObject json = event.getJson();

        switch (channel.toLowerCase()) {
            case Constant.REDIS_CHANNEL_PROFILE_TAG_CHANGE: {
                ProfileTagChangeMessage message = Pylon.getGson().fromJson(json, ProfileTagChangeMessage.class);

                if (message == null) return;

                Profile profile = Pylon.getProfileController().of(message.getId());

                if (profile == null) return;

                new ProfileTagChangeEvent(profile, message.getOldTag(), message.getTag()).call();
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_GROUP_CHANGE: {
                ProfileGroupChangeMessage message = Pylon.getGson().fromJson(json, ProfileGroupChangeMessage.class);

                if (message == null) return;

                Profile profile = Pylon.getProfileController().of(message.getId());

                if (profile == null) return;

                new ProfileGroupChangeEvent(profile, message.getChange(), message.getGroup()).call();
                break;
            }
        }
    }
}
