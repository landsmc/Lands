package br.lands.dev.arcade.game.list.simulator;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.game.list.simulator.kit.Kit;
import br.lands.dev.arcade.game.list.simulator.kit.menu.KitMenu;
import br.lands.dev.arcade.user.User;
import br.lands.dev.arcade.user.provider.types.simulator.SimulatorUser;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.level.LevelApi;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.event.IgnoreEvent;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import br.lands.dev.engine.member.type.practice.PracticeMember;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import br.lands.dev.engine.util.list.serialization.Serialization;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@IgnoreEvent
public class Simulator1v1 extends Arcade {

    public Simulator1v1(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_SIMULATOR_1V1, mapSource, minRooms, maxRooms);
    }

    @Override
    public void handleSidebar(User userObj) {
        SimulatorUser user = (SimulatorUser) userObj;

        Kit kit = user.getKit();

        Sidebar sidebar = user.getSidebar();

        Arena arena = user.getArena();

        PracticeMember member = user.getMember();

        sidebar.clear();
        sidebar.addRow("date", "§8" + arena.id());
        sidebar.blankRow();

        sidebar.addRow("mode", "Modo: §a" + arena.getModeName());

        ArcadeStats stats = member.getStats(getType());

        if (arena.isState(RoomState.PLAYING)) {
            sidebar.blankRow();

            handleTeamStyle(arena, sidebar);

            if (user.isPlayer()) {

                sidebar.blankRow();
                if (kit != null && !kit.isNone()) {
                    sidebar.addRow("kit", "Kit: §a" + kit.getName());
                }

                sidebar.blankRow();
                sidebar.addRow("level", "Seu nível: " + LevelApi.getDefaultLevelColor(member.getInfoLevel()));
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
            sidebar.addRow("winstreak", "Winstreak: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)));
        }

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getAccount());
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        SimulatorUser user = (SimulatorUser) SimulatorUser.of(player.getUniqueId());

        if (arena.isReady(player)) {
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

                    if (index == null || index.getType().equals(Material.AIR) || index.getType().equals(Material.MUSHROOM_SOUP))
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
