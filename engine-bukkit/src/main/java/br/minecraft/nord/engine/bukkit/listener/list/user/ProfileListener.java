package br.minecraft.nord.engine.bukkit.listener.list.user;

import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.backend.data.list.profile.ProfileData;
import br.minecraft.nord.engine.bukkit.BukkitEngine;
import br.minecraft.nord.engine.bukkit.api.protocol.ProtocolHandler;
import br.minecraft.nord.engine.bukkit.event.list.profile.objects.ProfileUpdateFieldEvent;
import br.minecraft.nord.engine.bukkit.service.manager.Manager;
import br.minecraft.nord.engine.bukkit.service.manager.list.PermissionManager;
import br.minecraft.nord.engine.bukkit.user.UserModel;
import br.minecraft.nord.engine.controller.list.ProfileController;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.profile.metadata.route.Route;
import br.minecraft.nord.engine.server.enums.ServerStyle;
import br.minecraft.nord.engine.util.Util;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import java.time.Instant;
import java.util.UUID;
import java.util.logging.Level;

public class ProfileListener implements Listener {

    private final ProfileData data;
    private final ProfileController controller;

    private final Manager manager;

    public ProfileListener() {
        this.data = Engine.getProfileData();
        this.controller = Engine.getProfileController();

        this.manager = BukkitEngine.getManager();
    }

    @EventHandler
    public void onProfileUpdate(ProfileUpdateFieldEvent event) {
        Profile profile = event.getProfile();

        if (Engine.getService().isOnlinePlayer(profile.getId()))
            controller.save(profile);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        UUID id = event.getUniqueId();
        String name = event.getName();

        Instant start = Instant.now();

        try {
            Profile profile = data.of(id, true);

            if (profile == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
                return;
            }

            controller.save(profile);

            event.allow();

            Engine.getLogger().info("[Profile] A conta de " + name + " foi inicializada. (" + Util.formatInstant(start) + ")");
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "[Profile] Erro ao tentar carregar a conta de " + name, e);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();

        Profile profile = controller.of(player.getUniqueId());

        if (profile != null)
            event.allow();
        else
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);

        Player player = event.getPlayer();

        Profile profile = controller.of(player.getUniqueId());

        if (profile == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        player.refresh();

        joinCheckup(player, profile);

        Engine.getLogger().info(player.getName() + " entrou.");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void quit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        handlePlayerExit(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void kick(PlayerKickEvent event) {
        event.setLeaveMessage(null);

        handlePlayerExit(event.getPlayer());
    }

    private void handlePlayerExit(Player player) {
        UserModel.remove(player.getUniqueId());

        controller.remove(player.getUniqueId());

        manager.getSidebar().remove(player.getUniqueId());
        manager.getMenu().remove(player.getUniqueId());

        manager.getCooldown().resetCooldown(player);

        PermissionManager.unloadPermissions(player);

        Engine.getLogger().info(player.getName() + " saiu.");
    }

    protected void joinCheckup(Player player, Profile profile) {
        if (!profile.hasTag(profile.getTag()))
            profile.setTag(profile.getMainTag());

        if (profile.getSkin().isValid())
            ProtocolHandler.changePlayerSkin(player, profile.getSkin());

        if (!Engine.getServerType().isStyle(ServerStyle.ARCADE_GAMES)) {
            profile.setRoute(Route.builder()
                    .serverPort(Engine.getServerPort())
                    .updatedAt(System.currentTimeMillis())
                    .build());
        }

        PermissionManager.loadPermissions(player);
    }
}
