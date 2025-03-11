package net.server.lands.engine.bukkit.service.task.list.pix;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.market.MapApi;
import net.server.lands.engine.api.pix.objects.order.PixOrder;
import net.server.lands.engine.bukkit.service.task.Task;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

public class PixMapTask extends Task {

    private final int timeToPay;
    private final int interval;

    public PixMapTask(Plugin plugin) {
        super(plugin);

        this.timeToPay = PixCache.getMapTimeToPay();
        this.interval = PixCache.getMapInterval();
    }

    @Override
    public void handle() {
        getPlugin().getServer().getScheduler().runTaskTimerAsynchronously(getPlugin(), this, interval * 20L, interval * 20L);
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {

            PixOrder order = Engine.getPixData().getLastOrder(player.getUniqueId());

            if (order == null) continue;

            long difference = System.currentTimeMillis() - order.getCreatedAt();
            long minutes = TimeUnit.MILLISECONDS.toMinutes(difference);

            if (minutes >= timeToPay)
                MapApi.removeUnpaidMap(player);
        }
    }
}
