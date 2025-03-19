package net.server.lands.engine.proxy.listener.list.user;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.mojang.status.MojangStatus;
import net.server.lands.engine.api.punishment.Punishment;
import net.server.lands.engine.api.punishment.enums.PunishmentCategory;
import net.server.lands.engine.backend.data.list.api.PunishmentData;
import net.server.lands.engine.backend.data.list.profile.ProfileData;
import net.server.lands.engine.controller.list.ProfileController;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.route.Route;
import net.server.lands.engine.proxy.ProxyEngine;
import net.server.lands.engine.proxy.event.list.profile.ProfileUpdateFieldEvent;
import net.server.lands.engine.util.list.Validator;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;

import static net.server.lands.engine.util.Util.formatInstant;

public class ProfileListener implements Listener {

    private final ProxyEngine engine;

    private final ProfileData data;
    private final ProfileController controller;

    private final PunishmentData punishmentData;

    private static final ExecutorService executor = Executors.newFixedThreadPool(10);

    public ProfileListener() {
        this.engine = ProxyEngine.getInstance();

        this.data = Engine.getProfileData();
        this.controller = Engine.getProfileController();

        this.punishmentData = Engine.getPunishmentData();
    }

    @EventHandler
    public void onProfileUpdateField(ProfileUpdateFieldEvent event) {
        Profile profile = event.getProfile();

        if (Engine.getService().isOnlinePlayer(profile.getId()))
            controller.save(profile);
    }

    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        PendingConnection connection = event.getConnection();

        String name = connection.getName(),
                address = connection.getAddress().getAddress().getHostAddress();

        event.registerIntent(engine);

        CompletableFuture.runAsync(() -> {

            // Verificando se o nome do jogador é válido
            if (!Validator.isNickname(name)) {
                event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n"
                        + "§cO seu nome atual é inválido."
                        + "§cTroque-o e tente entrar novamente!"
                        + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));

                event.setCancelled(true);
                return;
            }

            // Verificando se o jogador não tem um banimento pelo endereço
            Punishment punishment = punishmentData.get(address, PunishmentCategory.BAN);

            if (punishment != null) {
                event.setCancelReason(TextComponent.fromLegacyText(String.format(Constant.BAN_TEMPLATE_MESSAGE,
                        punishment.isTemporary() ? "temporariamente" : "permanentemente",
                        punishment.getReason().getName(),
                        punishment.getCode())));

                event.setCancelled(true);
                return;
            }

            // Verificando se o jogador já atingiu o limite de contas
            if (data.isLimitAlternatives(name, address)) {
                event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n"
                        + "§cO seu IP alcançou o limite de contas."
                        + "\n§cPara acessar, entre em uma conta existente."
                        + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));

                event.setCancelled(true);
                return;
            }

            // Verificando estado na Mojang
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

        }, executor).thenRun(() -> event.completeIntent(engine));

    }

    @EventHandler
    public void onLogin(LoginEvent event) {
        PendingConnection connection = event.getConnection();

        UUID id = connection.getUniqueId();
        String name = connection.getName();

        event.registerIntent(engine);

        // Verificando se o jogador não tem um banimento pelo ID
        Punishment punishment = punishmentData.get(id, PunishmentCategory.BAN);

        if (punishment != null) {
            event.setCancelReason(TextComponent.fromLegacyText(String.format(Constant.BAN_TEMPLATE_MESSAGE,
                    punishment.isTemporary() ? "temporariamente" : "permanentemente",
                    punishment.getReason().getName(),
                    punishment.getCode())));

            event.setCancelled(true);
            return;
        }

        if (!Engine.isSpecial(id)) {
            data.removeCache(id);

            event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n" +
                    "§cServidores indisponíveis no momento.\n" +
                    "§cTente novamente mais tarde!\n\n" +
                    "§cDúvidas? Consulte: §e" + Constant.SERVER_DISCORD));

            event.setCancelled(true);

            event.completeIntent(engine);
            return;
        }

        CompletableFuture.runAsync(() -> {
            Instant start = Instant.now();

            try {
                Profile profile = data.of(id, true);

                if (profile == null) {
                    profile = data.save(new Profile(id, name, connection.isOnlineMode()));

                    if (profile == null) {
                        data.removeCache(id);

                        event.setCancelled(true);

                        event.setCancelReason(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));
                        return;
                    }
                }

                profile.proxyEvaluation(connection);

                controller.save(profile);

                Engine.getLogger().info("[Profile] O perfil de " + name + " foi cadastrado. (Tempo médio: " + formatInstant(start) + ")");
            } catch (Exception e) {
                data.removeCache(id);

                event.setCancelled(true);

                event.setCancelReason(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));

                Engine.getLogger().log(Level.SEVERE, "Erro ao registrar a conta de " + name + " (" + id + ")", e);
            }
        }, executor).thenRun(() -> event.completeIntent(engine));
    }

    @EventHandler
    public void onPostLogin(PostLoginEvent event) {
        ProxiedPlayer player = event.getPlayer();

        Profile profile = controller.of(player.getUniqueId());

        if (profile == null) {
            player.disconnect(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));
            return;
        }

        profile.setOnline(true);

        profile.sendFriendsOnline();

        player.setTabHeader(TextComponent.fromLegacyText(Constant.SERVER_TAB_HEADER),
                TextComponent.fromLegacyText(Constant.SERVER_TAB_FOOTER));

        Engine.getLogger().info(player.getName() + " entrou.");
    }

    @EventHandler
    public void onPlayerDisconnect(PlayerDisconnectEvent event) {
        ProxiedPlayer player = event.getPlayer();

        Profile profile = controller.of(player.getUniqueId());

        if (profile != null) {
            profile.setRoute(Route.builder().build());

            profile.setOnline(false);

            profile.sendFriendQuitMessage();

            profile.updateLastJoin();

            Engine.getService().runTaskAsync(() -> {
                data.refreshData(profile.getId());

                data.startExpiration(profile);
            });

            Engine.getLogger().info(player.getName() + " saiu.");
        }
    }
}
