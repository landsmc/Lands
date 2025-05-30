package br.lands.dev.engine.bukkit.util.title.account;

import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.util.Util;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class TitleInfo {

    private final UUID host;
    private final Title title;

    private EntityArmorStand stand;

    private final Set<UUID> viewers = new HashSet<>();

    private final long appliedAt = System.currentTimeMillis();

    public boolean canRun() {
        return host != null && title != null && getPlayer() != null;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(host);
    }

    public void build() {

        if (!canRun()) return;

        Player host = getPlayer();

        Location location = host.getLocation().clone().add(0, 2.1, 0);

        this.handleArmorStand(location);

    }

    protected void handleArmorStand(Location location) {

        WorldServer server = ((CraftWorld) location.getWorld()).getHandle();

        EntityArmorStand stand = new EntityArmorStand(server);

        stand.setInvisible(true);

        stand.setCustomName(title.getText());
        stand.setCustomNameVisible(true);

        stand.setGravity(false);
        stand.setSmall(true);

        stand.setPosition(location.getX(), location.getY(), location.getZ());

        stand.getDataWatcher().watch(10, (byte) 0x10);

        this.stand = stand;

        this.spawnTo(getPlayer());
    }

    public void spawnTo(Player player) {
        if (stand == null) return;

        PacketPlayOutSpawnEntityLiving spawn = new PacketPlayOutSpawnEntityLiving(stand);

        this.sendPackets(player, spawn);

        viewers.add(player.getUniqueId());
    }

    public void update() {

        if (stand == null) return;

        Player host = getPlayer();

        Location location = host.getLocation().clone().add(0, 2.1, 0);

        stand.setPosition(location.getX(), location.getY(), location.getZ());

        PacketPlayOutEntityTeleport teleport = new PacketPlayOutEntityTeleport(stand);

        this.sendPackets(host, teleport);

        Bukkit.getOnlinePlayers().forEach(online -> {

            if (online.canSee(host) && !viewers.contains(online.getUniqueId()))
                this.spawnTo(online);
        });
    }

    protected void sendPackets(Player target, Object packet) {
        for (Player player : Bukkit.getOnlinePlayers()) {

            if (!player.canSee(target)) continue;

            ((CraftPlayer) player).getHandle().playerConnection.sendPacket((Packet<?>) packet);
        }
    }

    public void destroy() {
        if (stand != null) {
            stand.die();

            PacketPlayOutEntityDestroy destroy = new PacketPlayOutEntityDestroy(stand.getId());

            this.sendPackets(getPlayer(), destroy);
        }
    }
}