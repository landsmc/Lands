package br.lands.dev.arcade.game.arena;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.ArcadeHandler;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.account.Account;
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

        Account account = user.getAccount();

        Arcade arcade = getArcade();

PlayerUtil.refresh(player);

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
PlayerUtil.refresh(player);

        BukkitEngine.getManager().getCooldown().resetCooldown(player);

        Arcade arcade = user.getArcade();

        arcade.handleSidebar(user);
        arcade.buildHotbar(player);

        player.teleport(getLocation("spawn"));
    }

    @Override
    public void hideAndShow(Player player) {
        Engine.getExecutor().sync(() -> {
            for (Player target : Bukkit.getOnlinePlayers()) {
                if (player.equals(target)) continue;

                if (!player.getWorld().equals(target.getWorld()) || !target.getWorld().equals(player.getWorld())) {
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
