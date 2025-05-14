package net.server.lands.arcade.game.list.bedfight;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ArcadeStyle;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import net.server.lands.engine.util.list.serialization.Serialization;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.github.paperspigot.Title;

import java.util.Arrays;

@IgnoreEvent
public class BedFight1v1 extends Arcade {

    public BedFight1v1(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_BED_FIGHT_1V1, mapSource, minRooms, maxRooms);

        setStyle(ArcadeStyle.BED);

        getBlocksAllowedToBreak().addAll(Arrays.asList(Material.WOOD, Material.ENDER_STONE));
    }

    @Override
    public int getRespawnTime() {
        return 3;
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {
            User user = (User) User.of(player.getUniqueId());

            BukkitUtil.sendLeatherArmor(player, user.getTeam().getRgb());

            String base64 = user.getMember().getArcadeMenuBase64(getType());

            if (base64 != null)
                Serialization.sendInventoryToPlayerFromBase64WithColor(player, base64, Material.WOOL, ColorUtil.getIdByColor(user.getTeam().getColor()));

            BukkitUtil.handleInventoryInquisitive(player);

        } else
            handleDefaultHotbar(player);
    }

    @EventHandler
    public void onBedBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {
            User user = (User) User.of(player.getUniqueId());

            TeamPreset team = user.getTeam();

            Arena arena = user.getArena();

            Block block = event.getBlock();

            if (block.getType().name().contains("BED")) {
                Location location = block.getLocation();

                TeamPreset found = arena.getTeamByBed(location);

                if (team.isYourBed(location)) {
                    event.setCancelled(true);

                    player.sendMessage("§cVocê não pode destruir a sua própria cama.");
                    return;
                }

                if (found == null) {
                    event.setCancelled(true);

                    player.sendMessage("§cA cama do time não foi encontrada.");
                    return;
                }

                handleBedBreak(location);

                found.getPlayers().forEach(target -> target.sendTitle(new Title(
                        found.getColor() + "§lCAMA DESTRUÍDA",
                        "§7Você não vai mais renascer!",
                        0, 40, 90)));

                arena.send("",
                        "§f§lCAMA DESTRUÍDA §f" + Constant.ARROW_SYMBOL + "§7 A " + found.getColor() + "Cama do " + found.getName()
                        + "§7 foi destruída por " + team.getColor() + player.getName() + "§7.",
                        "");

                arena.sound(Sound.ENDERDRAGON_GROWL, 13, 1);

                this.updateTeamStyleAll(arena);
            }
        }
    }
}
