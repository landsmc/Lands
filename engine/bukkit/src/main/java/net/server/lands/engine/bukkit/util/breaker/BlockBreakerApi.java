package net.server.lands.engine.bukkit.util.breaker;

import com.comphenix.protocol.wrappers.BlockPosition;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.util.breaker.objects.BlockBreak;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BlockBreakerApi {

    private static final Map<BlockPosition, BlockBreak> breakingBlocks = new ConcurrentHashMap<>();

    static {
        new BukkitRunnable() {
            @Override
            public void run() {
                Iterator<Map.Entry<BlockPosition, BlockBreak>> iterator = breakingBlocks.entrySet().iterator();

                while (iterator.hasNext()) {
                    Map.Entry<BlockPosition, BlockBreak> entry = iterator.next();
                    BlockBreak task = entry.getValue();

                    if (task.update()) {
                        iterator.remove();
                    }
                }
            }
        }.runTaskTimer(BukkitEngine.getInstance(), 0, 1);
    }

    public static void remove(UUID ownerId) {
        breakingBlocks.values()
                .stream()
                .filter(search -> search.hasOwner() && search.getOwnerId().equals(ownerId))
                .findFirst().ifPresent(blockBreak -> breakingBlocks.remove(blockBreak.getBlockPosition()));
    }

    public static void remove(Location blocklocation) {
        breakingBlocks.values()
                .stream()
                .filter(blockBreak -> blockBreak.getBlockLocation().equals(blocklocation))
                .findFirst().ifPresent(blockBreak -> breakingBlocks.remove(blockBreak.getBlockPosition()));
    }

    public static void handleBreakEffect(Block block, int duration) {
        handleBreakEffect(null, block, duration);
    }

    public static void handleBreakEffect(Block block, int duration, boolean colored) {
        handleBreakEffect(null, block, duration, colored);
    }

    public static void handleBreakEffect(UUID ownerId, Block block, int duration) {
        handleBreakEffect(ownerId, block, duration, false);
    }

    public static void handleBreakEffect(UUID ownerId, Block block, int duration, boolean colored) {
        Location blockLocation = block.getLocation();

        BlockPosition blockPos = new BlockPosition(blockLocation.getBlockX(), blockLocation.getBlockY(), blockLocation.getBlockZ());
        int entityId = blockPos.hashCode();

        BlockBreak blockBreak = new BlockBreak(blockLocation, blockPos, block.getData(), entityId, duration, colored);

        if (ownerId != null)
            blockBreak.setOwnerId(ownerId);

        breakingBlocks.put(blockPos, blockBreak);
    }
}