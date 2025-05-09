package net.server.lands.engine.bukkit.listener.list.user;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.backend.data.list.api.RedirectData;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import net.server.lands.engine.bukkit.event.list.clan.ClanTagChangeEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.*;
import net.server.lands.engine.bukkit.service.manager.list.PermissionManager;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import net.server.lands.engine.bukkit.menu.server.clan.ClanMenu;
import net.server.lands.engine.bukkit.menu.server.clan.objects.member.ClanUsersMenu;
import net.server.lands.engine.bukkit.menu.server.clan.objects.tag.ClanTagMenu;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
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

        if (ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE)
            new ProfileTagChangeEvent(profile, profile.getOldTag(), profile.getTag()).call();
    }

    @EventHandler
    public void onProfileTagChange(ProfileTagChangeEvent event) {
        Profile profile = event.getProfile();

        TagBuilder tag = Engine.isArcadeServer() && UserModel.has(profile.getId())
                ? UserModel.of(profile.getId()).getTag()
                : profile.getTag();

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

    @EventHandler
    public void onProfilePrefixTypeChange(ProfilePrefixTypeChangeEvent event) {

        Profile profile = event.getProfile();

        TagBuilder tag = UserModel.has(profile.getId())
                ? UserModel.of(profile.getId()).getTag()
                : profile.getTag();

        TagHandler.updateTag(profile, tag);
    }
}
