package net.server.lands.arcade.game.list.soup;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

@IgnoreEvent
public class Soup1v1 extends Arcade {

    public Soup1v1(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_SOUP_1V1, mapSource, minRooms, maxRooms);
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        PlayerInventory inv = player.getInventory();

        if (arena.isReady(player)) {
            player.clearInventory();

            BukkitUtil.sendArmor(player, BukkitUtil.ArmorType.IRON);

            for (int i = 0; i < 9; i++)
                inv.setItem(i, Item.of(Material.MUSHROOM_SOUP));

            inv.setItem(0, Item.of(Material.DIAMOND_SWORD));
        } else
            handleDefaultHotbar(player);
    }
}
