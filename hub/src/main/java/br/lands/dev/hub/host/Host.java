package br.lands.dev.hub.host;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.hub.user.User;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.github.paperspigot.Title;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public class Host {

    private final Architect lobby;

    private final int id;

    private final World world;

    public Host(int id, World world) {
        this.lobby = Hub.getLoader().getArchitect();

        this.id = id;
        this.world = world;
    }

    private final List<User> users = new ArrayList<>();

    public void join(User user) {
        Player player = user.getPlayer();
        Account account = user.getAccount();
        if (!player.getWorld().equals(world) && !player.getWorld().getName().equalsIgnoreCase(world.getName())) {
            Location spawn = Hub.getLoader().getArchitect().getLocation(getWorld(), "spawn");

            if (spawn != null && account.isVip())
                spawn = spawn.clone().add(0, 3.8, 0);

            player.teleport(spawn != null ? spawn : world.getSpawnLocation());
        }

        player.setGameMode(GameMode.ADVENTURE);
        player.setWalkSpeed(0.25F);
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        if (user.getHost() != null)
            user.getHost().quit(user);

        this.users.add(user);
        boolean isVip = account.hasGroup(GroupType.APEX);
        player.setAllowFlight(isVip);
        player.setFlying(isVip);
        user.setHost(this);
        Hub.getLoader().getArchitect().join(player);
    }

    public void quit(final User user) {
        this.users.remove(user);

        BukkitEngine.getManager().getNpc().removeClients(user.getPlayer());
        BukkitEngine.getManager().getHologram().removeClients(user.getPlayer());

        user.setHost(null);
    }

    public List<User> getPlayingUsers() {
        return this.users.stream().filter(user -> !VanishHandler.has(user.getPlayer())).collect(Collectors.toList());
    }
//
//    public Location getSpawnLocation(User user) {
//
//        Location location = new Location(getWorld(), lobby.getX(), lobby.getY(), lobby.getZ(), lobby.getYaw(), lobby.getPitch());
//
//        return user.getAccount().hasPermission(Rank.LIGHT) ? location.clone().add(0, 1.5, 0) : location.add(0, 0, 0);
//    }

    public int getPercentage() {
        return (getPlayingUsers().size() * 100) / getMaxPlayers();
    }

    public boolean isFull() {
        return getPlayingUsers().size() >= getMaxPlayers();
    }

    public int getMaxPlayers() {
        return 30;
    }
}