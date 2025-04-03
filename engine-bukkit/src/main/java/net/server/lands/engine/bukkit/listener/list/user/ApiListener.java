package net.server.lands.engine.bukkit.listener.list.user;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.data.list.api.RedirectData;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import net.server.lands.engine.bukkit.api.option.ServerOptions;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerChatEvent;
import net.server.lands.engine.bukkit.service.event.list.profile.objects.ProfileClanInfoEvent;
import net.server.lands.engine.bukkit.service.menu.server.clan.ClanMenu;
import net.server.lands.engine.bukkit.service.menu.server.clan.objects.member.ClanUsersMenu;
import net.server.lands.engine.bukkit.service.menu.server.clan.objects.tag.ClanTagMenu;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class ApiListener implements Listener {

    private final RedirectData redirectData = Engine.getRedirectData();

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        event.setCancelled(true);

        if (profile == null) return;

        if (!profile.getToggle().isChatMessagesEnabled()) {
            profile.send("§cO seu chat está desativado. Utilize /prefs para alternar!");
            return;
        }

        if (!ServerOptions.CHAT_ENABLED && !profile.isStaffer()) {
            profile.send("§cO chat do servidor está desativado neste momento.");
            return;
        }

        new PlayerChatEvent(player, event.getMessage()).call();
    }

    @EventHandler
    public void onProfileClanInfo(ProfileClanInfoEvent event) {
        Profile profile = event.getProfile();

        Clan clan = event.getClan();

        Player player = Bukkit.getPlayer(profile.getId());

        ProfileClanInfoMessage.InfoType info = event.getInfo();

        switch (info) {
            case TAG: {
                new ClanTagMenu(player, clan, null).build();
                break;
            }

            case MEMBERS: {
                new ClanUsersMenu(player, clan, null).build();
                break;
            }

            default: {
                new ClanMenu(player, clan).build();
                break;
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerSpawnRedirect(PlayerSpawnLocationEvent event) {
        Player player = event.getPlayer();

        if (redirectData.has(player.getUniqueId())) {
            Player receiver = Bukkit.getPlayer(redirectData.get(player.getUniqueId()));

            redirectData.remove(player.getUniqueId());

            if (receiver != null) {
                event.setSpawnLocation(receiver.getLocation());

                player.sendMessage("§aEnviado para o " + receiver.getName() + "!");
            } else {
                player.sendMessage("§cNão foi possível encontrar o seu alvo.");
            }
        }
    }
}
