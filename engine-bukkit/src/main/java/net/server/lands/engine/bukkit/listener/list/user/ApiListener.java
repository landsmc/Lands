package net.server.lands.engine.bukkit.listener.list.user;

import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileClanInfoEvent;
import net.server.lands.engine.bukkit.menu.server.clan.ClanMenu;
import net.server.lands.engine.bukkit.menu.server.clan.objects.member.ClanUsersMenu;
import net.server.lands.engine.bukkit.menu.server.clan.objects.tag.ClanTagMenu;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ApiListener implements Listener {

    @EventHandler
    public void onProfileClanInfo(ProfileClanInfoEvent event) {
        Profile profile = event.getProfile();

        Clan clan = event.getClan();

        Player player = Bukkit.getPlayer(profile.getId());

        ProfileClanInfoMessage.InfoType info = event.getInfo();

        switch (info) {
            case TAG: {
                new ClanTagMenu(player, clan, null).handle();
                break;
            }

            case MEMBERS: {
                new ClanUsersMenu(player, clan, null).handle();
                break;
            }

            default: {
                new ClanMenu(player, clan).handle();
                break;
            }
        }
    }
}
