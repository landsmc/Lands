package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.event.list.clan.ClanTagChangeEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileClanModifyEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileGroupChangeEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.bukkit.service.manager.list.PermissionManager;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class UpdateListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncUpdate(AsyncUpdateEvent event) {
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

        TagHandler.updateTag(profile, event.getTag());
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
