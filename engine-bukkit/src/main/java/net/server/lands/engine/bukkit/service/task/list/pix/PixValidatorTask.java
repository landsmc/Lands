package net.server.lands.engine.bukkit.service.task.list.pix;

import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.bukkit.service.task.Task;
import org.bukkit.plugin.Plugin;

public class PixValidatorTask extends Task {

    public PixValidatorTask(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void handle() {
        if (PixCache.isAutomaticEnabled()) {
            int interval = PixCache.getAutomaticInterval();

            getPlugin().getServer().getScheduler().runTaskTimerAsynchronously(getPlugin(), this, interval * 20L, interval * 20L);
        }
    }

    @Override
    public void run() {

    }
}
