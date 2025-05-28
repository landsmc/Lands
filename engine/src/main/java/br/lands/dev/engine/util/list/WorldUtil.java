package br.lands.dev.engine.util.list;

import com.grinderwolf.swm.plugin.SWMPlugin;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class WorldUtil {

    public static void setup(World world) {
        world.setPVP(true);

        world.setDifficulty(Difficulty.NORMAL);

        world.setGameRuleValue("doMobSpawning", "false");
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setGameRuleValue("sendCommandFeedback", "false");
        world.setGameRuleValue("logAdminCommands", "false");

        world.setSpawnFlags(false, false);

        world.setStorm(false);
        world.setThundering(false);
        world.setWeatherDuration(Integer.MIN_VALUE);
        world.setThunderDuration(Integer.MIN_VALUE);

        world.setSpawnLocation(0, 50, 0);
        world.setAutoSave(false);
        world.setTime(6000);

        world.getEntities().forEach(Entity::remove);
    }

    public static void removeWorldsData(JavaPlugin plugin) {

        for (World world : plugin.getServer().getWorlds()) {
            Path worldFolder = world.getWorldFolder().toPath();

            FileUtil.deleteIfExists(worldFolder.resolve("stats"));
            FileUtil.deleteIfExists(worldFolder.resolve("playerdata"));
        }
    }

    public static void loadChunksAsync(World world, Location center, int radius, Runnable whenDone) {
        int centerX = center.getBlockX() >> 4;
        int centerZ = center.getBlockZ() >> 4;

        List<Chunk> chunksToLoad = new ArrayList<>();

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                Chunk chunk = world.getChunkAt(x, z);
                if (!chunk.isLoaded()) {
                    chunksToLoad.add(chunk);
                }
            }
        }

        if (chunksToLoad.isEmpty()) {
            whenDone.run();
            return;
        }

        // Carrega 5 chunks por tick (ajustável)
        int chunksPerTick = 5;

        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                for (int i = 0; i < chunksPerTick && index < chunksToLoad.size(); i++, index++) {
                    chunksToLoad.get(index).load();
                }

                if (index >= chunksToLoad.size()) {
                    cancel();
                    whenDone.run();
                }
            }
        }.runTaskTimer(SWMPlugin.getInstance(), 0L, 1L);
    }
}
