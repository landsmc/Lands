package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileClanModifyEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class UpdateListener implements Listener {

    @EventHandler
    public void onAsyncUpdate(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            Engine.getServerData().updatePlayerList(Bukkit.getOnlinePlayers().size());
        }
    }

    @EventHandler
    public void onProfileClanModify(ProfileClanModifyEvent event) {
        Profile profile = event.getProfile();

        Clan clan = event.getClan();

        // TODO: Alterar a tag do jogador
        new ProfileTagChangeEvent(profile, profile.getOldTag(), profile.getTag()).call();
    }

    @EventHandler
    public void onProfileTagChange(ProfileTagChangeEvent event) {
        Profile profile = event.getProfile();

        TagHandler.updateTag(profile, event.getTag());
    }
}
