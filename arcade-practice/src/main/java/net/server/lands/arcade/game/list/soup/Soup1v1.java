package net.server.lands.arcade.game.list.soup;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.Util;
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
    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        for (User user : arena.getUsers()) {
            Player player = user.getPlayer();

            if (player == null) continue;

            int ping = player.spigot().getPing();

            TeamPreset team = user.getTeam();

            sidebar.addRow(team.getCodeId(), user.getColoredName() + ": §7" + Util.formatNumber(ping) + "ms");
        }
    }

    @Override
    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (User user : arena.getUsers()) {
            Player player = user.getPlayer();

            if (player == null) continue;

            int ping = player.spigot().getPing();

            TeamPreset team = user.getTeam();

            sidebar.updateRow(team.getCodeId(), user.getColoredName() + ": " + Util.formatNumber(ping) + "ms");
        }
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        PlayerInventory inv = player.getInventory();

        if (arena.ok(player)) {
            player.clearInventory();

            BukkitUtil.sendArmor(player, BukkitUtil.ArmorType.IRON);

            for (int i = 0; i < 9; i++)
                inv.setItem(i, Item.of(Material.MUSHROOM_SOUP));

            inv.setItem(0, Item.of(Material.DIAMOND_SWORD));
        } else
            handleDefaultHotbar(player);
    }
}
