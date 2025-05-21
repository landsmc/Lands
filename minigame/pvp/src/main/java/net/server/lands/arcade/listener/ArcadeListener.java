package net.server.lands.arcade.listener;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.list.arena.objects.feast.Feast;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class ArcadeListener implements Listener {

    private final List<Material> ALLOWED_DROPS = Arrays.asList(
            Material.MUSHROOM_SOUP, Material.BOWL, Material.RED_MUSHROOM, Material.BROWN_MUSHROOM
    );

    @EventHandler
    public void onChat(PlayerChatEvent event) {
        User user = (User) User.of(event.getSender().getUniqueId());

        if (user == null) return;

        Profile profile = user.getProfile();

        Arena arena = user.getArena();
        TagBuilder tag = profile.getTag();

        Medal medal = profile.getMedal();

        String message = event.getMessage();

        arena.getProfiles().forEach(target -> target.send(
                (!medal.isNone() ? medal.getColoredSymbol() + " " : "")
                + tag.getByPrefix(target.getTagPrefix())
                + profile.getNickname()
                + ": " + (profile.isAllowColoredChat() ? "§f" + Util.color(message) : "§7" + message)
        ));
    }

    @EventHandler
    public void onTimer(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (ArcadeHandler holder : BukkitEngine.getManager().getArcade().getArcades()) {
                if (holder == null) continue;

                Arcade arcade = (Arcade) holder;

                List<Arena> arenaList = arcade.getArenas().stream().map(room -> (Arena) room).toList();

                arenaList.forEach(arcade::timer);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onPlayerDamage(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arcade arcade = user.getArcade();

        event.setCancelled(user.isProtected());

        /* Evento não cancelado */
        if (!event.isCancelled() && event.died()) {
            event.setCancelled(true);

            User killer = user.inCombat() ? (User) User.of(user.getCombat().getTarget().getUniqueId()) : null;

            arcade.handleDeath(user, killer);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDamageByPlayer(PlayerDamageTargetEvent event) {
        Player target = event.getTarget(), damager = event.getDamager();

        User user = (User) User.of(target.getUniqueId()),
                killer = (User) User.of(damager.getUniqueId());

        if (user == null || killer == null) {
            event.setCancelled(true);
            return;
        }

        Arcade arcade = user.getArcade();

        if (user.equals(killer)) {
            event.setCancelled(true);
            return;
        }

        if (user.isProtected() || killer.isProtected()) {
            event.setCancelled(true);
            return;
        }

        if (!event.isCancelled()) {
            if (event.died()) {
                event.setCancelled(true);

                arcade.handleDeath(user, killer);
            } else {
                user.setCombat(damager);
                killer.setCombat(target);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            event.setCancelled(true);
            return;
        }

        if (user.getArcade().getType() == ArcadeType.PVP_LAVA) {
            event.setCancelled(false);
            return;
        }

        if (user.isProtected()) {
            event.setCancelled(true);
            return;
        }

        Item item = event.getItemDrop();

        ItemStack stack = item.getItemStack();

        if (stack != null && !(ALLOWED_DROPS.contains(stack.getType()) || Arrays.stream(Feast.getFeastStacks()).anyMatch(search -> search.isSimilar(stack))))
            event.setCancelled(true);
    }
}
