package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.cooldown.Cooldown;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.manager.list.SidebarManager;
import net.server.lands.engine.bukkit.util.protocol.ProtocolHandler;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.bukkit.service.event.list.clan.ClanTagChangeEvent;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerCooldownEndEvent;
import net.server.lands.engine.bukkit.service.event.list.profile.objects.ProfileClanModifyEvent;
import net.server.lands.engine.bukkit.service.event.list.profile.objects.ProfileGroupChangeEvent;
import net.server.lands.engine.bukkit.service.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.bukkit.service.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.service.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.bukkit.service.manager.list.CooldownManager;
import net.server.lands.engine.bukkit.service.manager.list.PermissionManager;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class UpdateListener implements Listener {

    private final SidebarManager sidebarManager = BukkitEngine.getManager().getSidebar();
    private final CooldownManager cooldownManager = BukkitEngine.getManager().getCooldown();

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncUpdate(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.TICK)) {

            // Sidebar
            if (event.getTicks() % 2 == 0) {

                for (Sidebar sidebar : sidebarManager.list()) {
                    if (sidebar == null || sidebar.getOwner() == null || !sidebar.isAnimated()) continue;

                    sidebar.setTitle(sidebar.getAnimation().next());
                }
            }

            /* Cooldown */
            for (UUID uuid : cooldownManager.getCooldownMap().keySet()) {
                Player player = Bukkit.getPlayer(uuid);

                if (player != null) {
                    List<Cooldown> list = cooldownManager.getCooldownMap().get(uuid);
                    Iterator<Cooldown> iterator = list.iterator();

                    /* Get Cooldown */
                    Cooldown search = null;

                    while (iterator.hasNext()) {
                        Cooldown cooldown = iterator.next();

                        if (!cooldown.expired()) {
                            search = cooldown;
                            continue;
                        }

                        iterator.remove();

                        new PlayerCooldownEndEvent(player, cooldown).call();
                    }

                    /* Display Cooldown */
                    if (search != null && search.isShowBar()) {
                        cooldownManager.display(player, search);
                    } else if (list.isEmpty()) {
                        ProtocolHandler.sendBar(player, " ");

                        cooldownManager.getCooldownMap().remove(player.getUniqueId());
                    }
                }
            }
        }

        if (event.isType(UpdateType.SECOND)) {
            Engine.getServerData().updatePlayerList(Bukkit.getOnlinePlayers().size());

            // Se o servidor for de jogos, atualização de payloads
            if (Engine.isArcadeServer())
                BukkitEngine.getManager().getArcade().update();
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onProfileGroupChange(ProfileGroupChangeEvent event) {
        Profile profile = event.getProfile();

        Player player = Bukkit.getPlayer(profile.getId());

        // Troca de cargo superior, necessária atualização
        if (event.isRefresh()) {
            TagBuilder mainTag = profile.getMainTag();

            profile.setTag(mainTag);

            TagHandler.updateTag(profile, mainTag);
        }

        if (player != null)
            PermissionManager.loadPermissions(player);
    }

    @EventHandler
    public void onProfileClanModify(ProfileClanModifyEvent event) {
        Profile profile = event.getProfile();

        // TODO: Alterar a tag do jogador
        new ProfileTagChangeEvent(profile, profile.getOldTag(), profile.getTag()).call();
    }

    @EventHandler
    public void onProfileTagChange(ProfileTagChangeEvent event) {
        Profile profile = event.getProfile();

        TagBuilder tag = event.getTag();

        if (tag == null) return;

        TagHandler.updateTag(profile, tag);
    }

    @EventHandler
    public void onClanTagChange(ClanTagChangeEvent event) {
        Clan clan = event.getClan();

        clan.getUsers().keySet().forEach(id -> {
            Profile profile = Engine.getProfileController().of(id);

            if (profile != null)
                new ProfileTagChangeEvent(profile, profile.getOldTag(), profile.getTag()).call();
        });
    }
}
