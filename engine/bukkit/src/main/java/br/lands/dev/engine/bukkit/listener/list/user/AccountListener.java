package br.lands.dev.engine.bukkit.listener.list.user;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.toggle.Toggle;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.skin.Skin;
import br.lands.dev.engine.api.skin.enums.SkinCategory;
import br.lands.dev.engine.api.skin.texture.SkinTexture;
import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.backend.data.list.profile.AccountData;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import br.lands.dev.engine.bukkit.util.player.PlayerUtil;
import br.lands.dev.engine.bukkit.util.protocol.ProtocolHandler;
import br.lands.dev.engine.bukkit.event.list.account.objects.AccountUpdateFieldEvent;
import br.lands.dev.engine.bukkit.service.manager.Manager;
import br.lands.dev.engine.bukkit.service.manager.list.PermissionManager;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.bukkit.util.title.account.handler.TitleHandler;
import br.lands.dev.engine.controller.list.AccountController;
import br.lands.dev.engine.http.minecraft.MinecraftAccountService;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.whitelist.ServerWhitelist;
import br.lands.dev.engine.util.Util;
import com.mojang.authlib.properties.Property;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import java.time.Instant;
import java.util.UUID;
import java.util.logging.Level;

public class AccountListener implements Listener {

    private final AccountData data;
    private final AccountController controller;

    private final Manager manager;

    public AccountListener() {
        this.data = Engine.getAccountData();
        this.controller = Engine.getAccountController();

        this.manager = BukkitEngine.getManager();
    }

    @EventHandler
    public void onAccountUpdate(AccountUpdateFieldEvent event) {
        Account account = event.getAccount();

        if (Engine.getExecutor().isOnlinePlayer(account.getId())) {
            controller.save(account);

            UserModel model = UserModel.of(account.getId());

            if (model != null)
                model.setAccount(account);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        UUID id = event.getUniqueId();
        String name = event.getName();

        Instant start = Instant.now();

        try {
            Account account = data.of(id, true);

            if (account == null) {
                event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
                return;
            }

            Server server = Engine.getLocalServer();

            if (server != null) {
                ServerWhitelist whitelist = server.getWhitelist();

                if (whitelist.isEnabled() && !(whitelist.hasPlayer(name) || whitelist.hasGroup(account.getGroup().getType())) && !account.isStaffer()) {
                    data.removeCache(id);

                    event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Constant.SERVER_TITLE +
                            "\n\n§cOs servidores estão em manutenção. " +
                            "\nTente novamente mais tarde!" +
                            "\n\n§cDúvidas? Consulte: §e" + Constant.SERVER_DISCORD);
                    return;
                }
            }

            controller.save(account);

            event.allow();

            Engine.getLogger().info("[Account] A conta de " + name + " foi inicializada. (" + Util.formatInstant(start) + ")");
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "[Account] Erro ao tentar carregar a conta de " + name, e);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();

        Account account = controller.of(player.getUniqueId());

        if (account != null)
            event.allow();
        else
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, Constant.PROFILE_LOAD_FAILED_MESSAGE);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);

        Player player = event.getPlayer();

        Account account = controller.of(player.getUniqueId());

        if (account == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        PlayerUtil.refresh(player);

        joinCheckup(player, account);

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

        CollectibleOperator.unload(player);

        controller.remove(player.getUniqueId());

        manager.getSidebar().remove(player.getUniqueId());
        manager.getMenu().remove(player.getUniqueId());

        manager.getCooldown().resetCooldown(player);

        PermissionManager.unloadPermissions(player);
        TitleHandler.remove(player);

        Engine.getLogger().info(player.getName() + " saiu.");
    }

    protected void joinCheckup(Player player, Account account) {
        if (Engine.getServerType().isLobby() && !account.isUsingTitle(Title.empty()))
            TitleHandler.save(player, account.getTitle());

        if (!account.hasTag(account.getTag()))
            account.setTag(account.getMainTag());

        if (account.isUsingFake() || !player.getName().equalsIgnoreCase(account.getName()))
            ProtocolHandler.changePlayerName(player, account.getNickname(), false);

        if (!account.hasSkin()) {
            SkinTexture skinTexture = MinecraftAccountService.getSkinTexture(player.getUniqueId());
            Skin skin = new Skin(SkinCategory.OWN, player.getUniqueId(), player.getName(), skinTexture);
            account.setSkin(skin);
        }

        ProtocolHandler.changePlayerSkin(player, account.getSkin());

        if (!Engine.isArcadeServer())
            account.setRoute(Engine.getLocalServer());

        Toggle toggle = account.getToggle();
        if (toggle != null) {
            if (toggle.isAutoVanishEnabled())
                VanishHandler.handle(player);
        }

        PermissionManager.loadPermissions(player);
    }
}
