package net.server.lands.arcade.game.arena;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class Arena extends Room {

    public Arena(int id, ArcadeHandler arcade, Map map, Slot slot) {
        super(id, arcade, map, slot);
    }

    @Override
    public Arcade getArcade() {
        return (Arcade) super.getArcade();
    }

    @Override
    public World getWorld() {
        return Bukkit.getWorld(getArcade().getType().getName() + "-" + getId());
    }

    @Override
    public void onEnter(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Profile account = user.getProfile();

        Arcade arcade = getArcade();

        player.refresh();

        account.setArcadeRoute(this, user.getState());
        arcade.join(user);

        account.title("");

        BukkitEngine.getManager().getCooldown().resetCooldown(player);

        hideAndShow(player);

        getPlayers().add(player);
    }

    @Override
    public void onQuit(Player player) {
        getPlayers().remove(player);

        BukkitEngine.getManager().getHologram().removeClients(player);
    }

    public void spawn(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        user.setProtected(true);
        player.refresh();

        BukkitEngine.getManager().getCooldown().resetCooldown(player);

        Arcade arcade = user.getArcade();

        arcade.handleSidebar(user);
        arcade.buildHotbar(player);

        player.teleport(getLocation("spawn"));
    }

    @Override
    public void hideAndShow(Player player) {
        Engine.getExecutor().runTask(() -> {
            for (Player target : Bukkit.getOnlinePlayers()) {
                if (player.equals(target)) continue;

                if (!player.inWorld(target.getWorld()) || !target.inWorld(player.getWorld())) {
                    player.hidePlayer(target);
                    target.hidePlayer(player);
                } else {
                    player.showPlayer(target);
                    target.showPlayer(player);
                }
            }
        }, 5);
    }
}
