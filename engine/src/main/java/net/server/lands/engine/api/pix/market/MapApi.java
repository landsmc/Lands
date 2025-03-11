package net.server.lands.engine.api.pix.market;

import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;

import java.util.ArrayList;
import java.util.List;

public class MapApi {

    public static void update(MapMeta meta, Player player, OrderProduct product) {
        meta.setDisplayName(Util.color(PixCache.getMapName()));

        List<String> lore = new ArrayList<>();

        if (product != null)
            PixCache.getMapLore().forEach(element -> {
                String content = element.getAsString()
                        .replace("{product}", product.getName())
                        .replace("{player}", player.getName())
                        .replace("{date}", DateUtil.getSimpleDate(System.currentTimeMillis()));

                lore.add(Util.color(content));
            });

        meta.setLore(lore);
    }

    public static void removeUnpaidMap(Player player) {
        ItemStack map = BukkitUtil.getItemByType(player, Material.MAP);

        if (map != null && map.getItemMeta().getDisplayName().equalsIgnoreCase(PixCache.getMapName()))
            player.getInventory().removeItem(map);
    }
}
