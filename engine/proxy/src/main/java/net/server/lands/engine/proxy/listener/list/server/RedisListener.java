package net.server.lands.engine.proxy.listener.list.server;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.store.renderer.QRImage;
import net.server.lands.engine.http.mercadopago.MercadoPagoCheckout;
import net.server.lands.engine.api.store.payment.Payment;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.backend.database.type.redis.message.list.payment.PaymentGenerateMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.message.ProfileSendGlobalMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.route.ProfileRouteSendMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.server.ServerCommandMessage;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.route.Route;
import net.server.lands.engine.proxy.service.event.list.profile.ProfileUpdateFieldEvent;
import net.server.lands.engine.proxy.service.event.list.redis.RedisMessageEvent;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.util.list.Validator;
import redis.clients.jedis.Jedis;

import java.lang.reflect.Field;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static net.server.lands.engine.util.list.ReflectionUtil.getField;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        RedisChannel channel = event.getChannel();

        if (channel != null) {
            switch (channel) {
                case EXPIRATION: {
                    String key = event.getMessage();

                    if (key.toLowerCase().startsWith(Constant.REDIS_PROFILE_BACKUP_KEY)) {
                        String idFormat = key.substring(Constant.REDIS_PROFILE_BACKUP_KEY.length());

                        if (Validator.isValidUUID(idFormat)) {
                            UUID id = UUID.fromString(idFormat);

                            Engine.getExecutor().runTaskAsync(() -> Engine.getProfileData().refreshData(id));
                        }
                    }

                    break;
                }

                case PAYMENT_GENERATE: {
                    // Chamado quando vai gerar um novo pagamento

                    PaymentGenerateMessage message = event.getRedisMessage(PaymentGenerateMessage.class);

                    if (message == null) return;

                    Payment payment = message.getPayment();

                    ProxiedPlayer payer = ProxyServer.getInstance().getPlayer(payment.getPayerId());

                    if (payer == null) return;

                    String[] payloads = MercadoPagoCheckout.createPayment(message.getProduct(), payment.getPaidValue(), payment.getId());

                    if (payloads == null) {
                        payer.sendMessage(TextComponent.fromLegacyText("§cAconteceu um erro ao tentar gerar o seu pagamento!"));
                        return;
                    }

                    String url = payloads[1], qrCodeBased = payloads[0];

                    payment.setUrl(url);
                    payment.setQrCode(qrCodeBased);

                    CompletableFuture
                            .supplyAsync(() -> QRImage.serialize(qrCodeBased))
                            .thenAccept(image -> {
                                if (image != null) {
                                    try (Jedis jedis = Engine.getRedis().getResource()) {
                                        jedis.setex(Constant.PAYMENT_QR_IMAGE_KEY + payer.getUniqueId().toString(), 5, image);
                                    }
                                }
                            });

                    Engine.getPaymentData().save(payment);

                    break;
                }

                case PROFILE_UPDATE_FIELD: {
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

                case SERVER_COMMAND: {
                    ServerCommandMessage message = event.getRedisMessage(ServerCommandMessage.class);

                    if (message == null) return;
                    if (!message.getServer().equals(ProfileCommandProcessMessage.CommandServerType.PROXY)) return;

                    String command = message.getCommand().replace("/", "");

                    ProxyServer.getInstance().getPluginManager().dispatchCommand(ProxyServer.getInstance().getConsole(), command);
                    break;
                }

                case PROFILE_ROUTE_SEND: {
                    ProfileRouteSendMessage message = event.getRedisMessage(ProfileRouteSendMessage.class);

                    if (message == null) {
                        Engine.getLogger().warning("[Route-Search] Busca inválida. O conteúdo é vázio.");
                        return;
                    }

                    Route route = message.getRoute();

                    if (route == null) {
                        Engine.getLogger().warning("[Route-Search] Busca inválida. A rota é nula.");
                        return;
                    }

                    ProxiedPlayer player = ProxyServer.getInstance().getPlayer(message.getSender());

                    if (player == null) {
                        Engine.getLogger().warning("[Route-Search] Busca inválida. O jogador não foi encontrado.");
                        return;
                    }

                    Server server = Engine.getServerData().of(route.getServerType());

                    if (server == null || server.getServerInfo() == null) {
                        Engine.getLogger().warning("[Route-Search] Busca inválida. O servidor não foi encontrado.");

                        player.sendMessage(TextComponent.fromLegacyText(Constant.SERVER_NOT_FOUND_MESSAGE.formatted(route.getServerType().getName())));
                        return;
                    }

                    if (server.isWhitelistAndUnlist(player.getUniqueId())) {
                        player.sendMessage(TextComponent.fromLegacyText(
                                "§cEsta sala está disponível somente para membros da equipe."
                        ));
                        return;
                    }

                    player.connect(server.getServerInfo());

                    Engine.getLogger().info("[Route-Search] Busca realizada. Enviando " + player.getName() + " para " + server.getName() + " (" + server.getPort() + ")");
                    break;
                }

                case PROFILE_COMMAND_PROCESS: {
                    // Chamado quando um jogador tenta executar um comando

                    ProfileCommandProcessMessage message = event.getRedisMessage(ProfileCommandProcessMessage.class);

                    if (message == null || !message.isServer(ProfileCommandProcessMessage.CommandServerType.PROXY))
                        return;

                    ProxiedPlayer player = ProxyServer.getInstance().getPlayer(message.getSender());

                    if (player == null) return;

                    String command = message.getCommand().replace("/", "");

                    ProxyServer.getInstance().getPluginManager().dispatchCommand(player, command);
                    break;
                }

                case PROFILE_SEND_GLOBAL: {
                    // Chamado quando é para enviar uma mensagem para o jogador

                    ProfileSendGlobalMessage message = event.getRedisMessage(ProfileSendGlobalMessage.class);

                    if (message == null) return;

                    ProxiedPlayer player = ProxyServer.getInstance().getPlayer(message.getId());

                    if (player != null)
                        player.sendMessage(TextComponent.fromLegacyText(message.getMessage()));

                    break;
                }
            }
        }
    }
}
