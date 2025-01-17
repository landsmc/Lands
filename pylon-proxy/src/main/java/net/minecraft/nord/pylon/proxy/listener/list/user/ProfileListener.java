package net.minecraft.nord.pylon.proxy.listener.list.user;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.api.mojang.status.MojangStatus;
import net.minecraft.nord.pylon.backend.data.list.profile.ProfileData;
import net.minecraft.nord.pylon.controller.list.ProfileController;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.proxy.ProxyPylon;
import net.minecraft.nord.pylon.proxy.event.list.profile.ProfileUpdateFieldEvent;
import net.minecraft.nord.pylon.util.Util;
import net.minecraft.nord.pylon.util.list.Validator;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;

import static net.minecraft.nord.pylon.util.Util.formatInstant;

public class ProfileListener implements Listener {

    private final ProxyPylon pylon;

    private final ProfileData data;
    private final ProfileController controller;

    private static final ExecutorService executor = Executors.newFixedThreadPool(10);

    public ProfileListener() {
        this.pylon = ProxyPylon.getInstance();

        this.data = Pylon.getProfileData();
        this.controller = Pylon.getProfileController();
    }

    @EventHandler
    public void onProfileUpdateField(ProfileUpdateFieldEvent event) {
        Profile profile = event.getProfile();

        if (Pylon.getService().isOnlinePlayer(profile.getId()))
            controller.save(profile);
    }

    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        PendingConnection connection = event.getConnection();

        String name = connection.getName(),
                address = connection.getAddress().getAddress().getHostAddress();

        event.registerIntent(pylon);

        CompletableFuture.runAsync(() -> {

            // Verificando se o nome do jogador é válido
            if (!Validator.isNickname(name)) {
                pylon.getLogger().info("Ex0001");

                event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n"
                        + "§cO seu nome atual é inválido."
                        + "§cTroque-o e tente entrar novamente!"
                        + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));

                event.setCancelled(true);
                return;
            }

            // Verificando se o jogador já atingiu o limite de contas
            if (data.isLimitAlternatives(name, address)) {
                pylon.getLogger().info("Ex0002");

                event.setCancelReason(TextComponent.fromLegacyText(Constant.SERVER_TITLE + "\n\n"
                        + "§cO seu IP alcançou o limite de contas."
                        + "\n§cPara acessar, entre em uma conta existente."
                        + "\n\n§cAinda com problemas? Consulte: §e" + Constant.SERVER_DISCORD));

                event.setCancelled(true);
                return;
            }

            // Verificando estado na Mojang
            try {
                MojangStatus status = Pylon.getMojang().isOriginal(name);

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

                Pylon.getLogger().log(Level.SEVERE, "Erro ao verificar estado da conta de " + name + ".", e);
            }

        }, executor).thenRun(() -> event.completeIntent(pylon));

    }

    @EventHandler
    public void onLogin(LoginEvent event) {
        PendingConnection connection = event.getConnection();

        UUID id = connection.getUniqueId();

        String name = connection.getName(),
                address = connection.getAddress().getAddress().getHostAddress();

        event.registerIntent(pylon);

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

                // Atualizar dados da conta
                if (!profile.isOriginal() && connection.isOnlineMode())
                    profile.setOriginal(true);

                if (profile.getAddress() == null || !profile.hasAddress(address))
                    profile.setAddress(address);

                if (!profile.getNickname().equalsIgnoreCase(name))
                    profile.setName(name);

                data.cancelExpiration(profile);

                controller.save(profile);

                Pylon.getLogger().info("[Profile] O perfil de " + name + " foi inicializado. (Tempo médio: " + formatInstant(start) + ")");
            } catch (Exception e) {
                data.removeCache(id);

                event.setCancelled(true);

                event.setCancelReason(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));

                Pylon.getLogger().log(Level.SEVERE, "Erro ao registrar a conta de " + name + " (" + id + ")", e);
            }
        }, executor).thenRun(() -> event.completeIntent(pylon));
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

        System.out.println(profile.getNickname() + " entrou.");
    }

    @EventHandler
    public void onPlayerDisconnect(PlayerDisconnectEvent event) {
        ProxiedPlayer player = event.getPlayer();

        Profile profile = controller.of(player.getUniqueId());

        if (profile != null) {
            profile.setOnline(false);

            profile.updateLastJoin();

            data.startExpiration(profile);

            System.out.println(player.getName() + " saiu.");
        }
    }
}
