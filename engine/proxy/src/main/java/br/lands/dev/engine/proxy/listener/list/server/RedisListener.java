package br.lands.dev.engine.proxy.listener.list.server;

import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerSendRequesterMessage;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.store.renderer.QRImage;
import br.lands.dev.engine.http.mercadopago.MercadoPagoCheckout;
import br.lands.dev.engine.api.store.payment.Payment;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.backend.database.type.redis.message.list.payment.PaymentGenerateMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.AccountUpdateFieldMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.message.AccountSendGlobalMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.route.AccountRouteSendMessage;
import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerCommandMessage;
import br.lands.dev.engine.account.metadata.route.Route;
import br.lands.dev.engine.proxy.service.event.list.account.AccountUpdateFieldEvent;
import br.lands.dev.engine.proxy.service.event.list.redis.RedisMessageEvent;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.util.list.Validator;
import redis.clients.jedis.Jedis;

import java.lang.reflect.Field;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static br.lands.dev.engine.util.list.ReflectionUtil.getField;

public class RedisListener implements Listener {

    @EventHandler
    public void onRedisMessage(RedisMessageEvent event) {
        RedisChannel channel = event.getChannel();

        if (channel != null) {
            switch (channel) {
                case PAYMENT_GENERATE -> {
                    // Chamado quando vai gerar um novo pagamento

                    PaymentGenerateMessage message = event.getRedisMessage(PaymentGenerateMessage.class);

                    if (message == null) return;

                    Payment payment = message.getPayment();

                    ProxiedPlayer payer = ProxyServer.getInstance().getPlayer(payment.getPayerId());

                    if (payer == null) return;

                    CompletableFuture
                            .supplyAsync(() -> {
                                String[] payloads = MercadoPagoCheckout.createPayment(message.getProduct(), payment.getPaidValue(), payment.getId());

                                if (payloads == null) {
                                    ProxiedPlayer currentPayer = ProxyServer.getInstance().getPlayer(payment.getPayerId());
                                    if (currentPayer != null) {
                                        currentPayer.sendMessage(TextComponent.fromLegacyText("§cAconteceu um erro ao tentar gerar o seu pagamento!"));
                                    }

                                    return null;
                                }

                                return payloads;
                            })
                            .thenCompose(payloads -> {
                                if (payloads == null) {
                                    return CompletableFuture.completedFuture(null);
                                }

                                String url = payloads[1];
                                String qrCodeBased = payloads[0];

                                payment.setUrl(url);
                                payment.setQrCode(qrCodeBased);
                                return CompletableFuture.supplyAsync(() -> QRImage.serialize(qrCodeBased));
                            })
                            .thenAccept(qrImage -> {
                                if (qrImage != null) {
                                    CompletableFuture<Void> redisTask = CompletableFuture.runAsync(() -> {
                                        try (Jedis jedis = Engine.getRedis().getResource()) {
                                            System.out.println("Salvando QR Code no Redis");
                                            jedis.setex(Constant.PAYMENT_QR_IMAGE_KEY + payer.getUniqueId().toString(), 300, qrImage); // 5 minutos
                                        } catch (Exception e) {
                                            Engine.getLogger().log(Level.WARNING, "Erro ao salvar QR Code no Redis", e);
                                        }
                                    });

                                    CompletableFuture<Void> dbTask = CompletableFuture.runAsync(() -> {
                                        try {
                                            Engine.getPaymentData().save(payment);
                                            System.out.println("Payment salvo no banco de dados");
                                        } catch (Exception e) {
                                            Engine.getLogger().log(Level.SEVERE, "Erro ao salvar payment no banco", e);
                                        }
                                    });

                                    CompletableFuture.allOf(redisTask, dbTask)
                                            .whenComplete((result, throwable) -> {
                                                if (throwable != null) {
                                                    Engine.getLogger().log(Level.SEVERE, "Erro durante processamento do pagamento", throwable);
                                                } else {
                                                    System.out.println("Processamento do pagamento concluído com sucesso");
                                                }
                                            });
                                } else {
                                    CompletableFuture.runAsync(() -> {
                                        try {
                                            Engine.getPaymentData().save(payment);
                                            Engine.getLogger().log(Level.WARNING, "Payment salvo sem QR Code devido a erro na geração");
                                        } catch (Exception e) {
                                            Engine.getLogger().log(Level.SEVERE, "Erro ao salvar payment no banco", e);
                                        }
                                    });
                                }
                            })
                            .exceptionally(throwable -> {
                                Engine.getLogger().log(Level.SEVERE, "Erro geral no processamento do pagamento", throwable);

                                ProxiedPlayer currentPayer = ProxyServer.getInstance().getPlayer(payment.getPayerId());
                                if (currentPayer != null) {
                                    currentPayer.sendMessage(TextComponent.fromLegacyText("§cAconteceu um erro ao processar o seu pagamento!"));
                                }

                                return null;
                            });
                }

                case ACCOUNT_UPDATE_FIELD -> {
                    AccountUpdateFieldMessage message = event.getRedisMessage(AccountUpdateFieldMessage.class);

                    if (message == null) {
                        Engine.getLogger().warning("[Redis] Canal: " + channel + " - Mensagem nula.");
                        return;
                    }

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

                }

                case SERVER_COMMAND -> {
                    ServerCommandMessage message = event.getRedisMessage(ServerCommandMessage.class);

                    if (message == null) return;
                    if (!message.getServer().equals(AccountCommandProcessMessage.CommandServerType.PROXY)) return;

                    String command = message.getCommand().replace("/", "");

                    ProxyServer.getInstance().getPluginManager().dispatchCommand(ProxyServer.getInstance().getConsole(), command);
                }

                case SERVER_SEND_REQUESTER -> {
                    ServerSendRequesterMessage message = event.getRedisMessage(ServerSendRequesterMessage.class);

                    if (message == null) return;

                    ProxiedPlayer requester = ProxyServer.getInstance().getPlayer(message.getRequester());

                    if (requester == null) return;

                    String name = message.getServerName();

                    if (name == null || name.isBlank()) {
                        requester.sendMessage(TextComponent.fromLegacyText("§cO servidor solicitado não pode ser nulo ou vázio."));
                        return;
                    }

                    ServerInfo info = ProxyServer.getInstance().getServerInfo(name);

                    if (info == null) {
                        requester.sendMessage(TextComponent.fromLegacyText(Constant.SERVER_NOT_FOUND_MESSAGE.formatted(name)));
                        return;
                    }

                    requester.connect(info);
                }

                case ACCOUNT_ROUTE_SEND -> {
                    AccountRouteSendMessage message = event.getRedisMessage(AccountRouteSendMessage.class);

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

                    System.out.println("Enviando " + player.getName() + " para " + server.getName());

                    player.connect(server.getServerInfo());

                    Engine.getLogger().info("[Route-Search] Busca realizada. Enviando " + player.getName() + " para " + server.getName() + " (" + server.getPort() + ")");
                }

                case ACCOUNT_COMMAND_PROCESS -> {
                    // Chamado quando um jogador tenta executar um comando

                    AccountCommandProcessMessage message = event.getRedisMessage(AccountCommandProcessMessage.class);

                    if (message == null || !message.isServer(AccountCommandProcessMessage.CommandServerType.PROXY))
                        return;

                    ProxiedPlayer player = ProxyServer.getInstance().getPlayer(message.getSender());

                    if (player == null) return;

                    String command = message.getCommand().replace("/", "");

                    ProxyServer.getInstance().getPluginManager().dispatchCommand(player, command);
                }

                case ACCOUNT_SEND_GLOBAL -> {
                    // Chamado quando é para enviar uma mensagem para o jogador

                    AccountSendGlobalMessage message = event.getRedisMessage(AccountSendGlobalMessage.class);

                    if (message == null) return;

                    ProxiedPlayer player = ProxyServer.getInstance().getPlayer(message.getId());

                    if (player != null)
                        player.sendMessage(TextComponent.fromLegacyText(message.getMessage()));

                }
            }
        }
    }
}
