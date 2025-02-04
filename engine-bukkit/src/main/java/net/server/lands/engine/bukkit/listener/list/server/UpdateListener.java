package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileClanModifyEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileTagChangeEvent;
import net.server.lands.engine.profile.Profile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class UpdateListener implements Listener {

    @EventHandler
    public void onProfileClanModify(ProfileClanModifyEvent event) {
        Profile profile = event.getProfile();

        Clan clan = event.getClan();

        // TODO: Alterar a tag do jogador
        new ProfileTagChangeEvent(profile, profile.getOldTag(), profile.getTag()).call();
    }
}
