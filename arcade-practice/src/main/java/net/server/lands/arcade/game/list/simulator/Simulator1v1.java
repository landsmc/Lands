package net.server.lands.arcade.game.list.simulator;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.arcade.game.list.simulator.kit.menu.KitMenu;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.types.simulator.SimulatorUser;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.serialization.Serialization;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@IgnoreEvent
public class Simulator1v1 extends Arcade {

    public Simulator1v1(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_SIMULATOR_1V1, mapSource, minRooms, maxRooms);
    }

    @Override
    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        for (SimulatorUser user : arena.getUsers(SimulatorUser.class)) {

            Player player = user.getPlayer();

            if (player == null) continue;

            int ping = player.spigot().getPing();

            TeamPreset team = user.getTeam();

            sidebar.addRow(team.getCodeId(), user.getColoredName() + ": §7" + Util.formatNumber(ping) + "ms");
        }
    }

    @Override
    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (SimulatorUser user : arena.getUsers(SimulatorUser.class)) {

            Player player = user.getPlayer();

            if (player == null) continue;

            int ping = player.spigot().getPing();

            TeamPreset team = user.getTeam();

            sidebar.updateRow(team.getCodeId(), user.getColoredName() + ": " + Util.formatNumber(ping) + "ms");
        }
    }

    @Override
    public void handleSidebar(User userObj) {
        SimulatorUser user = (SimulatorUser) userObj;

        Kit kit = user.getKit();

        Sidebar sidebar = user.getSidebar();

        Arena arena = user.getArena();

        PracticeMember member = user.getMember();

        sidebar.clear();
        sidebar.addRow("date", "§7" + DateUtil.getCurrentDate() + " §8" + arena.id());
        sidebar.blankRow();

        sidebar.addRow("mode", "Modo: §a" + arena.getModeName());

        if (arena.isState(RoomState.PLAYING)) {
            sidebar.blankRow();

            handleTeamStyle(arena, sidebar);

            if (user.isPlayer()) {
                ArcadeStats stats = member.getStats(getType());

                sidebar.addRow("level", "Seu nível: " + member.getLevelId(getType()));
                sidebar.addRow("winstreak", "Winstreak: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)));
            } else
                sidebar.addRow("state", user.isVanish() ? "§cMODO VANISH" : "§eMODO ESPECTADOR");

        } else {
            sidebar.addRow("map", "Mapa: §a" + arena.getMap().getName());
            sidebar.blankRow();

            if (user.isPlayer()) {
                arena.handleTimer(sidebar);

                sidebar.blankRow();

                if (kit != null && !kit.isNone()) {
                    sidebar.addRow("kit", "Kit: §a" + kit.getName());
                }
            } else {
                sidebar.addRow("state", user.isVanish() ? "§cMODO VANISH" : "§eMODO ESPECTADOR");
                sidebar.blankRow();
            }

            sidebar.addRow("players", "Players: §a" + arena.getUsers().size() + "/" + arena.getMaxPlayers());
        }

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getProfile());
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        SimulatorUser user = (SimulatorUser) SimulatorUser.of(player.getUniqueId());

        if (arena.ok(player)) {
            String base64 = user.getMember().getArcadeMenuBase64(getType());

            if (base64 != null)
                Serialization.sendInventoryToPlayerFromBase64(player, base64);

            BukkitUtil.sendArmor(player, BukkitUtil.ArmorType.IRON);

            // Enviar itens customizados
            Kit kit = user.getKit();

            if (kit != null && !kit.getKitItems().isEmpty()) {
                int initialSlot = 4;
                for (ItemStack item : kit.getKitItems()) {
                    if (item == null || item.getType() == Material.AIR) continue;

                    // Checar se o slot é válido antes de tentar acessá-lo
                    if (initialSlot >= player.getInventory().getSize()) break;

                    ItemStack index = player.getInventory().getItem(initialSlot);

                    if (index == null || index.isType(Material.AIR) || index.isType(Material.MUSHROOM_SOUP))
                        player.getInventory().setItem(initialSlot, item);

                    initialSlot++;
                }
            }

        } else {
            handleDefaultHotbar(player);

            if (arena.isPreGame() && user.isPlayer())
                player.getInventory().setItem(0, Item.of(Material.CHEST, "§aSelecionar kit")
                        .interact(event -> new KitMenu(event.getPlayer()).build()));
        }
    }
}
