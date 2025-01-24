package br.minecraft.nord.engine.bukkit.api.permission.regex;

import br.minecraft.nord.engine.bukkit.BukkitEngine;
import br.minecraft.nord.engine.bukkit.api.permission.injector.CraftBukkitInterface;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.permissions.Permissible;
import org.bukkit.plugin.Plugin;

import java.util.logging.Level;

public class RegexPermissions implements Listener {

    private static RegexPermissions instance;

    private final Plugin plugin;
    private final PermissionList permsList;
    private final PEXPermissionSubscriptionMap subscriptionHandler;

    public RegexPermissions() {
        this.plugin = BukkitEngine.getInstance();

        // Inicializar injetores e manipuladores
        this.subscriptionHandler = PEXPermissionSubscriptionMap.inject(plugin, plugin.getServer().getPluginManager());
        this.permsList = PermissionList.inject(plugin.getServer().getPluginManager());

        // Injetar permissões para jogadores online
        injectAllPermissibles();

        instance = this;
    }

    /**
     * Retorna a instância atual do RegexPermissions.
     */
    public static RegexPermissions getInstance() {
        if (instance == null) {
            instance = new RegexPermissions();
        }
        return instance;
    }

    /**
     * Executado durante a desativação do plugin.
     */
    public void onDisable() {
        this.subscriptionHandler.uninject();
        this.uninjectAllPermissibles();
    }

    /**
     * Obtém a lista de permissões.
     */
    public PermissionList getPermissionList() {
        return this.permsList;
    }

    /**
     * Injeta permissões personalizadas no jogador.
     */
    public void injectPermissible(final Player player) {
        try {
            PermissiblePEX permissible = new PermissiblePEX(player, this.plugin);
            PermissibleInjector injector = new PermissibleInjector.ClassPresencePermissibleInjector(
                    CraftBukkitInterface.getCBClassName("entity.CraftHumanEntity"), "perm", true);

            if (injector.isApplicable(player)) {
                Permissible oldPerm = injector.inject(player, permissible);
                if (oldPerm != null) {
                    permissible.setPreviousPermissible(oldPerm);
                }
                permissible.recalculatePermissions();
            } else {
                plugin.getLogger().warning("Não foi possível injetar permissões para " + player.getName());
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao injetar permissões para " + player.getName(), e);
        }
    }

    /**
     * Injeta permissões para todos os jogadores online.
     */
    private void injectAllPermissibles() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            injectPermissible(player);
        }
    }

    /**
     * Remove permissões personalizadas de um jogador.
     */
    private void uninjectPermissible(final Player player) {
        try {
            PermissibleInjector injector = new PermissibleInjector.ClassPresencePermissibleInjector(
                    CraftBukkitInterface.getCBClassName("entity.CraftHumanEntity"), "perm", true);

            if (injector.isApplicable(player)) {
                Permissible currentPerm = injector.getPermissible(player);
                if (currentPerm instanceof PermissiblePEX) {
                    Permissible previousPerm = ((PermissiblePEX) currentPerm).getPreviousPermissible();
                    if (previousPerm != null) {
                        injector.inject(player, previousPerm);
                        plugin.getLogger().info("Permissões restauradas para " + player.getName());
                    }
                }
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao remover permissões para " + player.getName(), e);
        }
    }

    /**
     * Remove permissões de todos os jogadores online.
     */
    private void uninjectAllPermissibles() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            uninjectPermissible(player);
        }
    }

    // Eventos de ciclo de vida do jogador

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerLogin(PlayerLoginEvent event) {
        injectPermissible(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        uninjectPermissible(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerKick(PlayerKickEvent event) {
        uninjectPermissible(event.getPlayer());
    }
}
