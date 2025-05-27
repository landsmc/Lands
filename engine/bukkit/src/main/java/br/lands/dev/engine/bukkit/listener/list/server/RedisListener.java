package br.lands.dev.engine.bukkit.listener.list.server;

import br.lands.dev.engine.bukkit.event.list.account.objects.*;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.ArcadeHandler;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.party.Party;
import br.lands.dev.engine.api.skin.Skin;
import br.lands.dev.engine.api.skin.library.collection.cache.SkinCollectionCacheLoader;
import br.lands.dev.engine.api.store.payment.Payment;
import br.lands.dev.engine.api.store.payment.objects.product.PaymentProduct;
import br.lands.dev.engine.api.store.renderer.QRCodeRenderer;
import br.lands.dev.engine.api.store.renderer.QRImage;
import br.lands.dev.engine.backend.database.type.redis.message.list.arcade.ArcadeDuelMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.arcade.ArcadeRouteSearchMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.payment.PaymentCancelledMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.payment.PaymentGeneratedMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.payment.PaymentReceivedMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanModifyMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.friend.ProfileFriendSeeMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.nick.ProfileNickChangeMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.route.ProfileRouteArcadeSendMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.tag.ProfileTagChangeMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.teleport.ProfileTeleportRequestMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerCommandMessage;
import br.lands.dev.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.event.list.profile.objects.*;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.bukkit.util.protocol.ProtocolHandler;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.bukkit.event.list.redis.RedisMessageEvent;
import br.lands.dev.engine.bukkit.menu.profile.friend.FriendMenu;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.enums.ServerFlag;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.StringUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import redis.clients.jedis.Jedis;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static br.lands.dev.engine.util.list.ReflectionUtil.getField;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        switch (event.getChannel()) {
            case PAYMENT_GENERATED: {
                // Chamado quando um pagamento foi gerado

                PaymentGeneratedMessage message = event.getRedisMessage(PaymentGeneratedMessage.class);

                if (message == null) return;

                Payment payment = Engine.getPaymentData().get(message.getId());

                if (payment == null) return;

                Player payer = Bukkit.getPlayer(payment.getPayerId());

                if (payer == null) return;

                TextComponent text = new TextComponent("\n");

                text.addExtra("§6§m-----------------------------------------");
                text.addExtra("\n");
                text.addExtra(StringUtil.StringHelper.makeCenteredMessage("§b§lPAGAMENTO"));
                text.addExtra("\n\n");
                text.addExtra(StringUtil.StringHelper.makeCenteredMessage("§eEscaneie o §cQR Code§e em sua"));
                text.addExtra("\n");
                text.addExtra(StringUtil.StringHelper.makeCenteredMessage("§etela para realizar o §6pagamento§e!"));
                text.addExtra("\n\n");

                TextComponent paymentViaWebsite = new TextComponent("§cClique aqui para pagar via site.");

                paymentViaWebsite.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, payment.getUrl()));

                text.addExtra(paymentViaWebsite);
                text.addExtra("\n\n§6§m-----------------------------------------");

                payer.sendMessage(text);

                try (Jedis jedis = Engine.getRedis().getResource()) {
                    String key = Constant.PAYMENT_QR_IMAGE_KEY + payer.getUniqueId().toString();

                    if (!jedis.exists(key)) {
                        payer.sendMessage("§cNão foi possível gerar o seu QR Code de pagamento!");
                        return;
                    }

                    String base64 = jedis.get(key);

                    CompletableFuture
                            .supplyAsync(() -> QRImage.deserialize(base64))
                            .thenAccept(image -> {

                                if (image == null) {
                                    Engine.getLogger().warning("QR image retornou null para player " + payer.getName());
                                    return;
                                }

                                Engine.getExecutor().runTask(() -> {
                                    ItemStack map = QRCodeRenderer.handleQRCodeMapTo(payer, image);

                                    payer.getInventory().remove(Material.MAP);

                                    if (map != null)
                                        payer.getInventory().addItem(map);
                                });

                            });

                }

                break;
            }

            case PAYMENT_RECEIVED: {
                // Chamado quando um pagamento é concluído

                PaymentReceivedMessage message = event.getRedisMessage(PaymentReceivedMessage.class);

                if (message == null) return;

                Payment payment = message.getPayment();

                if (payment == null) return;

                PaymentProduct product = payment.getProduct();

                if (product == null) return;

                Account account = Engine.getProfileController().of(payment.getPayerId());

                if (account == null) return;

                Player player = account.player();

                if (player == null) return;

                player.getInventory().remove(Material.MAP);

                String name = Util.extractColor(product.getName());

                account.title("§a§lCOMPRA PROCESSADA!",
                        "§fO produto §e" + name + "§f foi adquirido!");

                account.send("",
                        "§aParabéns! A compra do produto " + name + " foi realizada com sucesso!",
                        "§aAgradecemos a compra, e aproveite ao máximo! ;)",
                        "");

                account.sound(Sound.LEVEL_UP);

                break;
            }

            case PAYMENT_CANCELLED: {
                // Chamado quando um pagamento é cancelado

                PaymentCancelledMessage message = event.getRedisMessage(PaymentCancelledMessage.class);

                if (message == null) return;

                Payment payment = message.getPayment();

                Account account = Engine.getProfileController().of(payment.getPayerId());

                if (account == null) return;

                Player player = account.player();

                player.getInventory().remove(Material.MAP);

                account.send("§cO seu pedido para o produto " + payment.getProduct().getName() + " foi cancelado!");
                account.sound(Sound.ANVIL_BREAK);

                break;
            }

            case ARROW_SOUND_GLOBAL: {

                Bukkit.getOnlinePlayers().forEach(player -> player.playSound(player.getLocation(), Sound.ARROW_HIT, 2f, 2f));
                break;
            }

            case ARCADE_ROUTE_SEARCH: {
                // Chamado quando o jogador busca uma partida 'arcade'

                ArcadeRouteSearchMessage message = event.getRedisMessage(ArcadeRouteSearchMessage.class);

                if (message == null) return;

                Account account = Engine.getProfileData().of(message.getSender());

                if (account == null) return;

                ArcadeRoute route = message.getRoute();

                if (!route.isValid()) {
                    Engine.getLogger().warning("[Arcade Route] Erro ao localizar a rota. Rota inválida!");
                    return;
                }

                Server server = Engine.getServerData().getServerList(s -> s.getType() == route.getArcade().getServer()).stream().findFirst().orElse(null);

                if (server == null) {
                    account.sendGlobal(String.format(Constant.SERVER_NOT_FOUND_MESSAGE, route.getArcade().getServer().getName()));
                    return;
                }

                if (!Engine.getServerType().equals(server.getType())) return;

                ArcadeHandler arcade = BukkitEngine.getManager().getArcade().read(route.getArcade());

                if (arcade == null) {
                    account.sendGlobal(Constant.ARCADE_INVALID_MESSAGE);
                    return;
                }

                account.sendGlobal("§aBuscando...");

                Room arena = arcade.matchMaking(account.getId(), route);

                if (arena == null) {
                    account.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    return;
                }

                if (account.hasParty()) {
                    Party party = account.getParty();

                    int totalReserves = 0;

                    if (party.isChief(account.getId())) {
                        // Adicionar reservas

                        List<UUID> reserves = party.getPossibleReserves(arena);

                        for (UUID id : reserves) {
                            arena.addReserve(id);

                            totalReserves++;
                        }
                    }

                    if (!arena.getReserves().isEmpty() && totalReserves > 0)
                        Engine.getLogger().info("[" + arena.id() + "/" + arcade.getType().getName() + "] "
                                + totalReserves + " reservas foram alocadas para a party '" + party.getId() + "'.");
                }

                Engine.getExecutor().runTask(() -> {
                    if (arena.isLoaded()) {
                        account.sendGlobal("§aEnviando para " + arena.id() + "...");

                        account.redirectTo(arena, route.getState());
                    } else {
                        account.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    }
                }, 3L);

                break;
            }

            case ARCADE_DUEL: {
                // Chamado quando 2 jogadores querem duelar

                ArcadeDuelMessage message = event.getRedisMessage(ArcadeDuelMessage.class);

                if (message == null) return;

                ArcadeRoute route = message.getRoute();

                if (!Engine.getServerType().equals(route.getArcade().getServer())) return;

                Account sender = Engine.getProfileData().of(message.getSender()),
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

                Engine.getExecutor().runTask(() -> {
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

            case PROFILE_ARCADE_SEND: {
                // Chamado quando precisa enviar o jogador para uma arena por /go, ou /spec;

                ProfileRouteArcadeSendMessage message = event.getRedisMessage(ProfileRouteArcadeSendMessage.class);

                if (message == null || !UserModel.has(message.getSender())) return;

                UserModel model = UserModel.of(message.getSender());

                ArcadeRoute route = message.getRoute();

                Account account = model.getAccount();

                ArcadeHandler arcade = BukkitEngine.getManager().getArcade().read(route.getArcade());

                if (arcade == null) {
                    account.sendGlobal(Constant.ARCADE_INVALID_MESSAGE);
                    return;
                }

                Room arena = arcade.matchMaking(account.getId(), route);

                if (arena == null) {
                    account.sendGlobal(Constant.ROOM_INVALID_MESSAGE);
                    return;
                }

                model.setOnlyState(route.getState());

                Engine.getExecutor().runTask(() -> arena.onEnter(model.getPlayer()));
                break;
            }

            case PROFILE_TELEPORT_REQUEST: {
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

            case PROFILE_UPDATE_FIELD: {
                // Chamado quando o jogador atualiza um campo da sua conta

                ProfileUpdateFieldMessage message = event.getRedisMessage(ProfileUpdateFieldMessage.class);

                if (message == null) return;

                try {
                    Account account = message.getAccount();

                    Field field = getField(Account.class, message.getField());

                    Object oldValue = field.get(account),
                            newValue = Engine.getGson().fromJson(message.getValue(), field.getGenericType());

                    field.setAccessible(true);
                    field.set(account, newValue);

                    new AccountUpdateFieldEvent(account, field, oldValue, newValue).call();
                } catch (Exception e) {
                    Engine.getLogger().log(Level.SEVERE, "[Redis] Erro ao realizar atualização de perfíl.", e);
                }

                break;
            }

            case SERVER_COMMAND: {
                // Chamado quando o servidor tenta executar um comando

                ServerCommandMessage message = event.getRedisMessage(ServerCommandMessage.class);

                if (message == null) return;
                if (!message.getServer().equals(ProfileCommandProcessMessage.CommandServerType.BUKKIT)) return;

                String command = message.getCommand().replace("/", "");

                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
                break;
            }

            case PROFILE_NICK_CHANGE: {
                // Chamado quando um jogador troca de nome

                ProfileNickChangeMessage message = event.getRedisMessage(ProfileNickChangeMessage.class);

                if (message == null || !message.isSameServer()) return;

                Account account = Engine.getProfileController().of(message.getSender());

                if (account == null || account.player() == null) {
                    Engine.getLogger().warning("[Nick-Change] Erro ao alterar nome. O jogador " + message.getSender() + " não foi encontrado.");
                    return;
                }

                Player bukkitPlayer = account.player();

                String name = message.getName();

                boolean reset = name.equalsIgnoreCase(account.getName());

                Skin skin = reset ? account.getMainSkin() : SkinCollectionCacheLoader.getRandomSkin();

                account.setSkin(skin);

                // Atualizando dados do jogador
                if (ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE) {
                    ProtocolHandler.changePlayerSkin(bukkitPlayer, skin, false);

                    TagBuilder tag = reset ? account.getMainTag() : Tag.DEFAULT.getBuilder();

                    account.setTag(tag);

                    TagHandler.updateTag(account, tag);
                }

                ProtocolHandler.changePlayerName(bukkitPlayer, name);

                account.send(reset
                        ? "§eVocê voltou para o seu nome original."
                        : "§aO seu apelido foi alterado para '" + name + "'.");

                Engine.getLogger().info("[Nick-Change] " + account.getName() + " trocou o nome para " + name + ".");

                new AccountNickChangeEvent(account, account.getFake().getLastNickname(), name).call();
                break;
            }

            case PROFILE_TAG_CHANGE: {
                // Chamado quando um jogador troca de tag

                ProfileTagChangeMessage message = event.getRedisMessage(ProfileTagChangeMessage.class);

                if (message == null) return;

                if (Engine.getServerType().hasFlag(ServerFlag.NON_CHANGE_TAG)) return;

                Account account = Engine.getProfileController().of(message.getId());

                if (account == null || account.player() == null) return;

                new AccountTagChangeEvent(account, message.getOldTag(), message.getTag()).call();
                break;
            }

            case PROFILE_GROUP_CHANGE: {
                // Chamado quando um jogador tem um grupo alterado em sua conta

                ProfileGroupChangeMessage message = event.getRedisMessage(ProfileGroupChangeMessage.class);

                if (message == null) return;

                Account account = Engine.getProfileController().of(message.getId());

                if (account == null) return;

                new AccountGroupChangeEvent(account, message.getChange(), message.getGroup(), message.isRefresh()).call();
                break;
            }

            case PROFILE_COMMAND_PROCESS: {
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
            case PROFILE_CLAN_MODIFY: {
                // Chamado sempre quando o usuário muda o seu clanId do "metadata"

                ProfileClanModifyMessage message = event.getRedisMessage(ProfileClanModifyMessage.class);

                if (message == null) return;

                Account account = message.getAccount();

                if (account != null && Engine.getExecutor().isOnlinePlayer(account.getId()))
                    new AccountClanModifyEvent(account, message.getClanId()).call();

                break;
            }

            case PROFILE_CLAN_INFO: {
                // Chamado sempre quando o usuário requisita informações de um clan

                ProfileClanInfoMessage message = event.getRedisMessage(ProfileClanInfoMessage.class);

                if (message == null) return;

                Account account = message.getAccount();

                if (account != null && Engine.getExecutor().isOnlinePlayer(account.getId()))
                    new AccountClanInfoEvent(account, message.getClan(), message.getInfo()).call();

                break;
            }

            case PROFILE_FRIEND_SEE: {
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
