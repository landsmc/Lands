package net.server.lands.engine.bukkit.listener.list.user;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.data.list.profile.ProfileData;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.util.protocol.ProtocolHandler;
import net.server.lands.engine.bukkit.service.event.list.profile.objects.ProfileUpdateFieldEvent;
import net.server.lands.engine.bukkit.service.manager.Manager;
import net.server.lands.engine.bukkit.service.manager.list.PermissionManager;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.controller.list.ProfileController;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.whitelist.ServerWhitelist;
import net.server.lands.engine.util.Util;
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

        if (Engine.getExecutor().isOnlinePlayer(profile.getId())) {
            controller.save(profile);

            UserModel model = UserModel.of(profile.getId());

            if (model != null)
                model.setProfile(profile);
        }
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

            Server server = Engine.getLocalServer();

            if (server != null) {
                ServerWhitelist whitelist = server.getWhitelist();

                if (whitelist.isEnabled() && !(whitelist.hasPlayer(name) || whitelist.hasGroup(profile.getGroup().getType())) && !profile.isStaffer()) {
                    data.removeCache(id);

                    event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.SERVER_TITLE +
                            "\n\n§cOs servidores estão em manutenção. \nTente novamente mais tarde!" +
                            "\n\n§cDúvidas? Consulte: §e" + Constant.SERVER_DISCORD);
                    return;
                }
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

        if (profile.isUsingFake())
            ProtocolHandler.changePlayerName(player, profile.getNickname(), false);

        if (profile.hasSkin())
            ProtocolHandler.changePlayerSkin(player, profile.getSkin());

        if (!Engine.isArcadeServer())
            profile.setRoute(Engine.getLocalServer());

        PermissionManager.loadPermissions(player);
    }
}
