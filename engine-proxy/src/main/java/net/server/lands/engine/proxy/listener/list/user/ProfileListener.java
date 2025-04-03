package net.server.lands.engine.proxy.listener.list.user;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.*;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.mojang.status.MojangStatus;
import net.server.lands.engine.api.party.Party;
import net.server.lands.engine.api.party.objects.reconnect.PartyReconnect;
import net.server.lands.engine.api.punishment.enums.PunishmentCategory;
import net.server.lands.engine.backend.data.list.api.PunishmentData;
import net.server.lands.engine.backend.data.list.profile.ProfileData;
import net.server.lands.engine.controller.list.ProfileController;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.route.Route;
import net.server.lands.engine.proxy.ProxyEngine;
import net.server.lands.engine.proxy.service.event.list.profile.ProfileUpdateFieldEvent;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.whitelist.ServerWhitelist;
import net.server.lands.engine.util.list.Validator;
import net.server.lands.engine.util.list.cache.CacheProvider;
import org.apache.commons.lang3.tuple.Pair;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.logging.Level;

import static net.server.lands.engine.util.Util.formatInstant;

public class ProfileListener implements Listener {

    private final ProxyEngine engine;

    private final ProfileData data;
    private final ProfileController controller;
    private final PunishmentData punishmentData;

    private static final ExecutorService executor = Executors.newCachedThreadPool();

    private static final CacheProvider<Pair<String, String>, Boolean> accountLimitCache = new CacheProvider<>(
            key -> Engine.getProfileData().isLimitAlternatives(key.getLeft(), key.getRight()),
            Duration.ofHours(1),
            1000
    );

    public ProfileListener() {
        this.engine = ProxyEngine.getInstance();
        this.data = Engine.getProfileData();
        this.controller = Engine.getProfileController();
        this.punishmentData = Engine.getPunishmentData();
    }

    @EventHandler
    public void onProfileUpdateField(ProfileUpdateFieldEvent event) {
        Profile profile = event.getProfile();
        if (Engine.getService().isOnlinePlayer(profile.getId())) {
            controller.save(profile);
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
            return;
        }

        if (punishmentData.get(address, PunishmentCategory.BAN) != null) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.BAN_TEMPLATE_MESSAGE));
            event.setCancelled(true);
            return;
        }

        if (accountLimitCache.get(Pair.of(name, address))) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE +
                    "\n\n§cO seu IP alcançou o limite de contas. Entre em uma conta existente." +
                    "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));
            event.setCancelled(true);
            return;
        }

        try {
            MojangStatus status = Engine.getMojang().isOriginal(name);

            if (status.equals(MojangStatus.UNKNOWN)) {
                event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n"
                        + "§cNão foi possível verificar a sua conexão. (Ex0001)"
                        + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));

                event.setCancelled(true);
                return;
            }

            connection.setOnlineMode(status.equals(MojangStatus.OK));

            // Padronizando UUID para jogadores piratas baseando no nome
            if (status.equals(MojangStatus.FAILED))
                connection.setUniqueId(UUID.nameUUIDFromBytes(("OfflinePlayer:" + name.toUpperCase()).getBytes(StandardCharsets.UTF_8)));

        } catch (Exception e) {
            event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n"
                    + "§cNão foi possível verificar a sua conexão. (Ex0002)"
                    + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));

            event.setCancelled(true);

            Engine.getLogger().log(Level.SEVERE, "Erro ao verificar estado da conta de " + name + ".", e);
        }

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

        Profile profile = Optional.ofNullable(data.of(id, true))
                .orElseGet(() -> data.save(new Profile(id, name, connection.isOnlineMode())));

        if (profile == null) {
            data.removeCache(id);

            event.setCancelled(true);
            event.setCancelReason(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));
            return;
        }

        Server server = Engine.getLocalServer();

        if (server != null) {
            ServerWhitelist whitelist = server.getWhitelist();

            if (whitelist.isEnabled() && !(whitelist.hasPlayer(name) || whitelist.hasGroup(profile.getGroup().getType())) && !profile.isStaffer()) {
                data.removeCache(id);

                event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE +
                        "\n\n§cOs servidores estão em manutenção. \nTente novamente mais tarde!" +
                        "\n\n§cDúvidas? Consulte: §e" + Constant.SERVER_DISCORD));
                event.setCancelled(true);

                event.completeIntent(engine);
                return;
            }
        }

        profile.proxyEvaluation(connection);
        controller.save(profile);

        Engine.getLogger().info("[Profile] O perfil de " + name + " foi carregado. Tempo: " + formatInstant(start));

        event.completeIntent(engine);
    }

    @EventHandler
    public void onPostLogin(PostLoginEvent event) {
        ProxiedPlayer player = event.getPlayer();

        Profile profile = controller.of(player.getUniqueId());

        if (profile != null) {
            profile.setOnline(true);
            profile.sendFriendsOnline();

            // Se tiver reconexão de party, reconectar o jogador
            PartyReconnect reconnect = Engine.getPartyData().getReconnect(player.getUniqueId());

            if (reconnect != null && !reconnect.hasExpired() && reconnect.getParty() != null) {
                Party party = reconnect.getParty();

                Engine.getPartyData().removeReconnect(player.getUniqueId());

                party.reconnect(profile);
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

        Profile profile = controller.of(player.getUniqueId());

        if (profile != null) {
            profile.setOnline(false);
            profile.setRoute(Route.builder().build());

            profile.updateLastJoin();
            profile.sendFriendQuitMessage();

            if (profile.hasParty())
                profile.getParty().disconnect(profile);

            data.refreshData(profile.getId());
            data.startExpiration(profile);
        }

        Engine.getLogger().info(player.getName() + " saiu.");
    }
}
