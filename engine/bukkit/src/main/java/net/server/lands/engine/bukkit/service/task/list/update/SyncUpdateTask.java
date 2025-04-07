package net.server.lands.engine.bukkit.service.task.list.update;

import net.server.lands.engine.bukkit.service.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.service.event.list.update.type.list.SyncUpdateEvent;
import net.server.lands.engine.bukkit.service.task.Task;
import org.bukkit.plugin.Plugin;

public class SyncUpdateTask extends Task {

    private long ticks;

    public SyncUpdateTask(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void handle() {
        getPlugin().getServer().getScheduler().runTaskTimer(getPlugin(), this, 0L, 1L);
    }

    @Override
    public void run() {
        ticks++;

        UpdateType type = ticks % 20 == 0 ? UpdateType.SECOND
                : ticks % 1200 == 0 ? UpdateType.MINUTE
                : ticks % 72000 == 0 ? UpdateType.HOUR : UpdateType.TICK;

        new SyncUpdateEvent(type, ticks).call();
    }
}