package br.lands.dev.engine.bukkit.listener.list.user;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.backend.data.list.api.RedirectData;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanInfoMessage;
import br.lands.dev.engine.bukkit.event.list.clan.ClanTagChangeEvent;
import br.lands.dev.engine.bukkit.event.list.account.objects.*;
import net.server.lands.engine.bukkit.event.list.profile.objects.*;
import br.lands.dev.engine.bukkit.service.manager.list.PermissionManager;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import br.lands.dev.engine.bukkit.menu.server.clan.ClanMenu;
import br.lands.dev.engine.bukkit.menu.server.clan.objects.member.ClanUsersMenu;
import br.lands.dev.engine.bukkit.menu.server.clan.objects.tag.ClanTagMenu;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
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

        Account account = Engine.getProfileController().of(player.getUniqueId());

        event.setCancelled(true);

        if (account == null) return;

        if (!account.getToggle().isChatMessagesEnabled()) {
            account.send("§cO seu chat está desativado. Utilize /prefs para alternar!");
            return;
        }

        if (!ServerOptions.CHAT_ENABLED && !account.isStaffer()) {
            account.send("§cO chat do servidor está desativado neste momento.");
            return;
        }

        new PlayerChatEvent(player, event.getMessage()).call();
    }

    @EventHandler
    public void onProfileClanInfo(AccountClanInfoEvent event) {
        Account account = event.getAccount();

        Clan clan = event.getClan();

        Player player = Bukkit.getPlayer(account.getId());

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
    public void onProfileGroupChange(AccountGroupChangeEvent event) {
        Account account = event.getAccount();

        Player player = Bukkit.getPlayer(account.getId());

        // Troca de cargo superior, necessária atualização
        if (event.isRefresh()) {
            TagBuilder mainTag = account.getMainTag();

            account.setTag(mainTag);

            TagHandler.updateTag(account, mainTag);
        }

        if (player != null)
            PermissionManager.loadPermissions(player);
    }

    @EventHandler
    public void onProfileClanModify(AccountClanModifyEvent event) {
        Account account = event.getAccount();

        if (ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE)
            new AccountTagChangeEvent(account, account.getOldTag(), account.getTag()).call();
    }

    @EventHandler
    public void onProfileTagChange(AccountTagChangeEvent event) {
        Account account = event.getAccount();

        TagBuilder tag = Engine.isArcadeServer() && UserModel.has(account.getId())
                ? UserModel.of(account.getId()).getTag()
                : account.getTag();

        if (tag == null) return;

        TagHandler.updateTag(account, tag);
    }

    @EventHandler
    public void onClanTagChange(ClanTagChangeEvent event) {
        Clan clan = event.getClan();

        clan.getUsers().keySet().forEach(id -> {
            Account account = Engine.getProfileController().of(id);

            if (account != null)
                new AccountTagChangeEvent(account, account.getOldTag(), account.getTag()).call();
        });
    }

    @EventHandler
    public void onProfilePrefixTypeChange(AccountPrefixTypeChangeEvent event) {

        Account account = event.getAccount();

        TagBuilder tag = UserModel.has(account.getId())
                ? UserModel.of(account.getId()).getTag()
                : account.getTag();

        TagHandler.updateTag(account, tag);
    }
}
