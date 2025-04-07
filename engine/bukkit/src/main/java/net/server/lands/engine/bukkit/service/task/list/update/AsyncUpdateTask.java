package net.server.lands.engine.bukkit.service.task.list.update;

import net.server.lands.engine.bukkit.service.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.service.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.bukkit.service.task.Task;
import org.bukkit.plugin.Plugin;

public class AsyncUpdateTask extends Task {

    private long ticks;

    public AsyncUpdateTask(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void handle() {
        getPlugin().getServer().getScheduler().runTaskTimerAsynchronously(getPlugin(), this, 0L, 1L);
    }

    @Override
    public void run() {
        ticks++;

        UpdateType type = ticks % 20 == 0 ? UpdateType.SECOND
                : ticks % 1200 == 0 ? UpdateType.MINUTE
                : ticks % 72000 == 0 ? UpdateType.HOUR : UpdateType.TICK;

        new AsyncUpdateEvent(type, ticks).call();
    }
}