package net.minecraft.nord.pylon.bukkit.listener.list.user;

import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.backend.data.list.profile.ProfileData;
import net.minecraft.nord.pylon.bukkit.BukkitPylon;
import net.minecraft.nord.pylon.bukkit.api.protocol.ProtocolHandler;
import net.minecraft.nord.pylon.bukkit.event.list.profile.objects.ProfileUpdateFieldEvent;
import net.minecraft.nord.pylon.bukkit.service.manager.Manager;
import net.minecraft.nord.pylon.bukkit.service.manager.list.PermissionManager;
import net.minecraft.nord.pylon.bukkit.user.UserModel;
import net.minecraft.nord.pylon.controller.list.ProfileController;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.route.Route;
import net.minecraft.nord.pylon.server.Server;
import net.minecraft.nord.pylon.server.enums.ServerStyle;
import net.minecraft.nord.pylon.util.Util;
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
        this.data = Pylon.getProfileData();
        this.controller = Pylon.getProfileController();

        this.manager = BukkitPylon.getManager();
    }

    @EventHandler
    public void onProfileUpdate(ProfileUpdateFieldEvent event) {
        Profile profile = event.getProfile();

        if (Pylon.getService().isOnlinePlayer(profile.getId()))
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

            Pylon.getLogger().info("[Profile] A conta de " + name + " foi inicializada. (" + Util.formatInstant(start) + ")");
        } catch (Exception e) {
            Pylon.getLogger().log(Level.SEVERE, "[Profile] Erro ao tentar carregar a conta de " + name, e);
        }

        event.allow();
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

        Pylon.getLogger().info(player.getName() + " entrou.");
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

        Pylon.getLogger().info(player.getName() + " saiu.");
    }

    protected void joinCheckup(Player player, Profile profile) {
        if (!profile.hasTag(profile.getTag()))
            profile.setTag(profile.getMainTag());

        if (profile.getSkin().isValid())
            ProtocolHandler.changePlayerSkin(player, profile.getSkin());

        if (!Pylon.getServerType().isStyle(ServerStyle.ARCADE_GAMES)) {
            profile.setRoute(Route.builder()
                    .serverPort(Pylon.getServerPort())
                    .updatedAt(System.currentTimeMillis())
                    .build());
        }

        PermissionManager.loadPermissions(player);
    }
}
