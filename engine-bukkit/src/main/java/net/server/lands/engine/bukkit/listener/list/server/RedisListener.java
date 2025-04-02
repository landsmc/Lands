package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.party.Party;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.api.skin.library.collection.cache.SkinCollectionCacheLoader;
import net.server.lands.engine.backend.database.type.redis.message.list.arcade.ArcadeDuelMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.arcade.ArcadeRouteSearchMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanModifyMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.friend.ProfileFriendSeeMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.nick.ProfileNickChangeMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.route.ProfileRouteArcadeSendMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.tag.ProfileTagChangeMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.teleport.ProfileTeleportRequestMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.server.ServerCommandMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.option.ServerOptions;
import net.server.lands.engine.bukkit.api.protocol.ProtocolHandler;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.event.list.profile.objects.*;
import net.server.lands.engine.bukkit.event.list.redis.RedisMessageEvent;
import net.server.lands.engine.bukkit.menu.profile.friend.FriendMenu;
import net.server.lands.engine.bukkit.user.UserModel;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerFlag;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

import static net.server.lands.engine.util.list.ReflectionUtil.getField;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        String channel = event.getChannel();

        switch (channel.toLowerCase()) {
            case Constant.REDIS_CHANNEL_ARCADE_ROUTE_SEARCH: {
                // Chamado quando o jogador busca uma partida 'arcade'

                ArcadeRouteSearchMessage message = event.getRedisMessage(ArcadeRouteSearchMessage.class);

                if (message == null) return;

                Profile profile = Engine.getProfileData().of(message.getSender());

                if (profile == null) return;

                ArcadeRoute route = message.getRoute();

                if (!route.isValid()) {
                    Engine.getLogger().warning("[Arcade Route] Erro ao localizar a rota. Rota inválida!");
                    return;
                }

                Server server = Engine.getServerData().getServerList(s -> s.getType() == route.getArcade().getServer()).stream().findFirst().orElse(null);

                if (server == null) {
                    profile.sendGlobal(String.format(Constant.SERVER_NOT_FOUND_MESSAGE, route.getArcade().getServer().getName()));
                    return;
                }

                if (!Engine.getServerType().equals(server.getType())) return;

                ArcadeHandler arcade = BukkitEngine.getManager().getArcade().read(route.getArcade());

                if (arcade == null) {
                    profile.sendGlobal(Constant.ARCADE_INVALID_MESSAGE);
                    return;
                }

                profile.sendGlobal("§aBuscando...");

                Room arena = arcade.matchMaking(profile.getId(), route);

                if (arena == null) {
                    profile.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    return;
                }

                if (profile.hasParty()) {
                    Party party = profile.getParty();

                    int totalReserves = 0;

                    if (party.isChief(profile.getId())) {
                        // Adicionar reservas

                        List<UUID> reserves = party.getPossibleReserves(arena.getSlot());

                        for (UUID id : reserves) {
                            arena.addReserve(id);

                            totalReserves++;
                        }
                    }

                    if (!arena.getReserves().isEmpty() && totalReserves > 0)
                        Engine.getLogger().info("[" + arena.id() + "/" + arcade.getType().getName() + "] "
                                + totalReserves + " reservas foram alocadas para a party '" + party.getId() + "'.");
                }

                Engine.getService().runTask(() -> {
                    if (arena.isLoaded()) {
                        profile.sendGlobal("§aEnviando para " + arena.id() + "...");

                        profile.redirectTo(arena, route.getState());
                    } else {
                        profile.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    }
                }, 3L);

                break;
            }

            case Constant.REDIS_CHANNEL_ARCADE_DUEL_MESSAGE: {
                // Chamado quando 2 jogadores querem duelar

                ArcadeDuelMessage message = event.getRedisMessage(ArcadeDuelMessage.class);

                if (message == null) return;

                ArcadeRoute route = message.getRoute();

                if (!Engine.getServerType().equals(route.getArcade().getServer())) return;

                Profile sender = Engine.getProfileData().of(message.getSender()),
                        receiver = Engine.getProfileData().of(message.getReceiver());

                if (sender == null || receiver == null) return;

                ArcadeHandler arcade = BukkitEngine.getManager().getArcade().read(route.getArcade());

                if (arcade == null) {
                    sender.sendGlobal(Constant.ARCADE_INVALID_MESSAGE);
                    receiver.sendGlobal(Constant.ARCADE_INVALID_MESSAGE);

                    return;
                }

                Room arena = arcade.createArena(route);

                if (arena == null) {
                    sender.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    receiver.sendGlobal(Constant.ROOM_INVALID_MESSAGE);

                    return;
                }

                arena.addReserve(sender.getId());
                arena.addReserve(receiver.getId());

                arena.setReserved(true);

                Engine.getService().runTask(() -> {
                    if (arena.isLoaded()) {
                        sender.sendGlobal("§aEnviando para " + arena.id() + "...");
                        receiver.sendGlobal("§aEnviando para " + arena.id() + "...");

                        sender.redirectTo(arena, route.getState());
                        receiver.redirectTo(arena, route.getState());
                    } else {
                        sender.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                        receiver.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    }
                }, 3L);

                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_ARCADE_SEND_MESSAGE: {
                // Chamado quando precisa enviar o jogador para uma arena por /go, ou /spec;

                ProfileRouteArcadeSendMessage message = event.getRedisMessage(ProfileRouteArcadeSendMessage.class);

                if (message == null || !UserModel.has(message.getSender())) return;

                UserModel model = UserModel.of(message.getSender());

                ArcadeRoute route = message.getRoute();

                Profile profile = model.getProfile();

                ArcadeHandler arcade = BukkitEngine.getManager().getArcade().read(route.getArcade());

                if (arcade == null) {
                    profile.sendGlobal(Constant.ARCADE_INVALID_MESSAGE);
                    return;
                }

                Room arena = arcade.matchMaking(profile.getId(), route);

                if (arena == null) {
                    profile.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    return;
                }

                model.setOnlyState(route.getState());

                Engine.getService().runTask(() -> arena.onEnter(model.getPlayer()));
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_TELEPORT_REQUEST_MESSAGE: {
                // Chamado quando o jogador tenta teleportar até outro

                ProfileTeleportRequestMessage message = event.getRedisMessage(ProfileTeleportRequestMessage.class);

                if (message == null) return;

                Player sender = Bukkit.getPlayer(message.getSender()),
                        receiver = Bukkit.getPlayer(message.getReceiver());

                if (sender == null) return;

                if (receiver == null) {
                    sender.sendMessage("§cO seu alvo não foi localizado.");
                    return;
                }

                sender.teleport(receiver);

                sender.sendMessage("§aEnviado para '" + sender.getName() + "'");
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_FIELD_UPDATE: {
                // Chamado quando o jogador atualiza um campo da sua conta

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

            case Constant.REDIS_CHANNEL_SERVER_COMMAND: {
                // Chamado quando o servidor tenta executar um comando

                ServerCommandMessage message = event.getRedisMessage(ServerCommandMessage.class);

                if (message == null) return;
                if (!message.getServer().equals(ProfileCommandProcessMessage.CommandServerType.BUKKIT)) return;

                String command = message.getCommand().replace("/", "");

                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_NICK_CHANGE: {
                // Chamado quando um jogador troca de nome

                ProfileNickChangeMessage message = event.getRedisMessage(ProfileNickChangeMessage.class);

                if (message == null || !message.isSameServer()) return;

                Profile profile = Engine.getProfileController().of(message.getSender());

                if (profile == null || profile.player() == null) {
                    Engine.getLogger().warning("[Nick-Change] Erro ao alterar nome. O jogador " + message.getSender() + " não foi encontrado.");
                    return;
                }

                Player bukkitPlayer = profile.player();

                String name = message.getName();

                boolean reset = name.equalsIgnoreCase(profile.getName());

                Skin skin = reset ? profile.getMainSkin() : SkinCollectionCacheLoader.getRandomSkin();

                profile.setSkin(skin);

                // Atualizando dados do jogador
                if (ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE) {
                    ProtocolHandler.changePlayerSkin(bukkitPlayer, skin, false);

                    TagBuilder tag = reset ? profile.getMainTag() : Tag.DEFAULT.getBuilder();

                    profile.setTag(tag);

                    TagHandler.updateTag(profile, tag);
                }

                ProtocolHandler.changePlayerName(bukkitPlayer, name);

                profile.send(reset
                        ? "§eVocê voltou para o seu nome original."
                        : "§aO seu apelido foi alterado para '" + name + "'.");

                Engine.getLogger().info("[Nick-Change] " + profile.getName() + " trocou o nome para " + name + ".");
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_TAG_CHANGE: {
                // Chamado quando um jogador troca de tag

                ProfileTagChangeMessage message = event.getRedisMessage(ProfileTagChangeMessage.class);

                if (message == null) return;

                if (Engine.getServerType().hasFlag(ServerFlag.NON_CHANGE_TAG)) return;

                Profile profile = Engine.getProfileController().of(message.getId());

                if (profile == null || profile.player() == null) return;

                new ProfileTagChangeEvent(profile, message.getOldTag(), message.getTag()).call();
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_GROUP_CHANGE: {
                // Chamado quando um jogador tem um grupo alterado em sua conta

                ProfileGroupChangeMessage message = event.getRedisMessage(ProfileGroupChangeMessage.class);

                if (message == null) return;

                Profile profile = Engine.getProfileController().of(message.getId());

                if (profile == null) return;

                new ProfileGroupChangeEvent(profile, message.getChange(), message.getGroup(), message.isRefresh()).call();
                break;
            }

            case Constant.REDIS_CHANNEL_PROFILE_COMMAND_PROCESS: {
                // Chamado quando um jogador tenta executar um comando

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

            case Constant.REDIS_CHANNEL_PROFILE_FRIEND_SEE_MESSAGE: {
                // Chamado para abrir inventário de amigos

                ProfileFriendSeeMessage message = event.getRedisMessage(ProfileFriendSeeMessage.class);

                if (message == null) return;

                Player player = Bukkit.getPlayer(message.getId());

                if (player != null)
                    new FriendMenu(player, null).build();

                break;
            }
        }
    }
}
