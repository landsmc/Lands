package br.lands.dev.engine.proxy.listener.list.user;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.*;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.http.minecraft.MinecraftAccountService;
import br.lands.dev.engine.http.minecraft.objects.MinecraftStatus;
import br.lands.dev.engine.api.party.Party;
import br.lands.dev.engine.api.party.objects.reconnect.PartyReconnect;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.backend.data.list.api.PunishmentData;
import br.lands.dev.engine.backend.data.list.profile.AccountData;
import br.lands.dev.engine.controller.list.AccountController;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.route.Route;
import br.lands.dev.engine.proxy.ProxyEngine;
import br.lands.dev.engine.proxy.service.event.list.account.AccountUpdateFieldEvent;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.whitelist.ServerWhitelist;
import br.lands.dev.engine.util.list.Validator;
import br.lands.dev.engine.util.list.cache.CacheProvider;
import org.apache.commons.lang3.tuple.Pair;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.*;

import static br.lands.dev.engine.util.Util.formatInstant;

public class AccountListener implements Listener {

    private final ProxyEngine engine;

    private final AccountData data;
    private final AccountController controller;
    private final PunishmentData punishmentData;

    private static final ExecutorService executor = Executors.newCachedThreadPool();

    private static final CacheProvider<Pair<String, String>, Boolean> accountLimitCache = new CacheProvider<>(
            key -> Engine.getAccountData().isLimitAlternatives(key.getLeft(), key.getRight()),
            Duration.ofHours(1),
            1000
    );

    public AccountListener() {
        this.engine = ProxyEngine.getInstance();
        this.data = Engine.getAccountData();
        this.controller = Engine.getAccountController();
        this.punishmentData = Engine.getPunishmentData();
    }

    @EventHandler
    public void onProfileUpdateField(AccountUpdateFieldEvent event) {
        Account account = event.getAccount();
        if (Engine.getExecutor().isOnlinePlayer(account.getId())) {
            controller.save(account);
        }
    }

    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        PendingConnection connection = event.getConnection();
        String name = connection.getName();
        String address = connection.getAddress().getAddress().getHostAddress();

        event.registerIntent(engine);

        if (!Validator.isNickname(name)) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE +
                    "\n\n§cO seu nome atual é inválido. Troque-o e tente novamente!" +
                    "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));
            event.setCancelled(true);

            event.completeIntent(engine);
            return;
        }

        if (punishmentData.get(address, PunishmentCategory.BAN) != null) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.BAN_TEMPLATE_MESSAGE));
            event.setCancelled(true);

            event.completeIntent(engine);
            return;
        }

        if (accountLimitCache.get(Pair.of(name, address))) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE +
                    "\n\n§cO seu IP alcançou o limite de contas. Entre em uma conta existente." +
                    "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));
            event.setCancelled(true);

            event.completeIntent(engine);
            return;
        }

        MinecraftStatus status = MinecraftAccountService.getMinecraftStatus(name);

        if (status == MinecraftStatus.ERROR) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n"
                    + "§cNão foi possível verificar a sua conexão. (Ex0001)"
                    + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));

            event.setCancelled(true);

            event.completeIntent(engine);
            return;
        }

        connection.setOnlineMode(status == MinecraftStatus.ORIGINAL);

        // Padronizando UUID para jogadores piratas baseando no nome
        if (status == MinecraftStatus.PIRATE)
            connection.setUniqueId(UUID.nameUUIDFromBytes(("OfflinePlayer:" + name.toUpperCase()).getBytes(StandardCharsets.UTF_8)));

        event.completeIntent(engine);
    }

    @EventHandler
    public void onLogin(LoginEvent event) {
        PendingConnection connection = event.getConnection();

        UUID id = connection.getUniqueId();
        String name = connection.getName();

        event.registerIntent(engine);

        if (punishmentData.get(id, PunishmentCategory.BAN) != null) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.BAN_TEMPLATE_MESSAGE));
            event.setCancelled(true);
            return;
        }

        Instant start = Instant.now();

        Account account = Optional.ofNullable(data.of(id, true))
                .orElseGet(() -> data.save(new Account(id, name, connection.isOnlineMode())));

        if (account == null) {
            data.removeCache(id);

            event.setCancelled(true);
            event.setCancelReason(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));
            return;
        }

        Server server = Engine.getLocalServer();

        if (server != null) {
            ServerWhitelist whitelist = server.getWhitelist();

            if (whitelist.isEnabled() && !(whitelist.hasPlayer(name) || whitelist.hasGroup(account.getGroup().getType())) && !account.isStaffer()) {
                data.removeCache(id);

                event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE +
                        "\n\n§cOs servidores estão em manutenção. \nTente novamente mais tarde!" +
                        "\n\n§cDúvidas? Consulte: §e" + Constant.SERVER_DISCORD));
                event.setCancelled(true);

                event.completeIntent(engine);
                return;
            }
        }

        account.proxyEvaluation(connection);
        controller.save(account);

        Engine.getLogger().info("[Account] O perfil de " + name + " foi carregado. Tempo: " + formatInstant(start));

        event.completeIntent(engine);
    }

    @EventHandler
    public void onPostLogin(PostLoginEvent event) {
        ProxiedPlayer player = event.getPlayer();

        Account account = controller.of(player.getUniqueId());

        if (account != null) {
            account.setOnline(true);
            account.sendFriendsOnline();

            // Se tiver reconexão de party, reconectar o jogador
            PartyReconnect reconnect = Engine.getPartyData().getReconnect(player.getUniqueId());

            if (reconnect != null && !reconnect.hasExpired() && reconnect.getParty() != null) {
                Party party = reconnect.getParty();

                party.reconnect(account);

                Engine.getPartyData().removeReconnect(player.getUniqueId());
            }

            player.setTabHeader(TextComponent.fromLegacyText(Constant.SERVER_TAB_HEADER),
                    TextComponent.fromLegacyText(Constant.SERVER_TAB_FOOTER));

            Engine.getLogger().info(player.getName() + " entrou.");
        } else
            player.disconnect(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));
    }

    @EventHandler
    public void onPlayerDisconnect(PlayerDisconnectEvent event) {
        ProxiedPlayer player = event.getPlayer();

        Account account = controller.of(player.getUniqueId());

        if (account != null) {
            account.setOnline(false);
            account.setRoute(Route.builder().build());

            account.updateLastJoin();
            account.sendFriendQuitMessage();

            if (account.hasParty())
                account.getParty().disconnect(account);

            data.startExpiration(account);
        }

        Engine.getLogger().info(player.getName() + " saiu.");
    }
}
