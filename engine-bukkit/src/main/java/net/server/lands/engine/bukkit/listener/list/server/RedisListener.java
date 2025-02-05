package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanModifyMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.tag.ProfileTagChangeMessage;
import net.server.lands.engine.bukkit.event.list.profile.objects.*;
import net.server.lands.engine.bukkit.event.list.redis.RedisMessageEvent;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.lang.reflect.Field;
import java.util.logging.Level;

import static net.server.lands.engine.util.list.ReflectionUtil.getField;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        String channel = event.getChannel();

        switch (channel.toLowerCase()) {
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

            case Constant.REDIS_CHANNEL_PROFILE_TAG_CHANGE: {
                ProfileTagChangeMessage message = event.getRedisMessage(ProfileTagChangeMessage.class);

                if (message == null) return;

                Profile profile = Engine.getProfileController().of(message.getId());

                if (profile == null) return;

                new ProfileTagChangeEvent(profile, message.getOldTag(), message.getTag()).call();
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_GROUP_CHANGE: {
                ProfileGroupChangeMessage message = event.getRedisMessage(ProfileGroupChangeMessage.class);

                if (message == null) return;

                Profile profile = Engine.getProfileController().of(message.getId());

                if (profile == null) return;

                Engine.getLogger().info("Mensagem recebida no bukkit, chamando evento");

                new ProfileGroupChangeEvent(profile, message.getChange(), message.getGroup(), message.isRefresh()).call();
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_COMMAND_PROCESS: {
                // Chamando quando um jogador tenta executar um comando

                ProfileCommandProcessMessage message = event.getRedisMessage(ProfileCommandProcessMessage.class);

                if (message == null || !message.isServer(ProfileCommandProcessMessage.CommandServerType.BUKKIT)) return;

                Player player = Bukkit.getPlayer(message.getSender());

                if (player == null) return;

                String command = message.getCommand().replace("/", "");

                player.performCommand(command);
                break;
            }

            /* Mensagens do clan */
            case Constant.REDIS_CHANNEL_PROFILE_CLAN_MODIFY: {
                // Chamado sempre quando o usuário muda o seu clanId do "metadata"

                ProfileClanModifyMessage message = event.getRedisMessage(ProfileClanModifyMessage.class);

                if (message == null) return;

                Profile profile = message.getProfile();

                if (profile != null && Engine.getService().isOnlinePlayer(profile.getId()))
                    new ProfileClanModifyEvent(profile, message.getClanId()).call();

                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_CLAN_INFO: {
                // Chamado sempre quando o usuário requisita informações de um clan

                ProfileClanInfoMessage message = event.getRedisMessage(ProfileClanInfoMessage.class);

                if (message == null) return;

                Profile profile = message.getProfile();

                if (profile != null && Engine.getService().isOnlinePlayer(profile.getId()))
                    new ProfileClanInfoEvent(profile, message.getClan(), message.getInfo()).call();

                break;
            }
        }
    }
}
