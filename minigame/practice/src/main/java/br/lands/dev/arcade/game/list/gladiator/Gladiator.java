package br.lands.dev.arcade.game.list.gladiator;

import br.lands.dev.arcade.Practice;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPreset;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import br.lands.dev.engine.event.IgnoreEvent;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import br.lands.dev.engine.util.list.serialization.Serialization;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.github.paperspigot.Title;

@IgnoreEvent
public class Gladiator extends Arcade {

    public Gladiator(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_GLADIATOR_1V1, mapSource, minRooms, maxRooms);
    }

    @Override
    public void handleQuit(Player player) {
        player.removeMetadata("trapped", Practice.getInstance());
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {
            User user = (User) User.of(player.getUniqueId());

            String base64 = user.getMember().getArcadeMenuBase64(getType());

            if (base64 != null)
                Serialization.sendInventoryToPlayerFromBase64(player, base64);

            BukkitUtil.sendArmor(player, BukkitUtil.ArmorType.IRON);
        } else
            handleDefaultHotbar(player);
    }

    @EventHandler
    public void onClickGlass(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.hasBlock() && isAllowedToReceive(player)) {
            Block clicked = event.getClickedBlock();

            if (clicked.getType().equals(Material.GLASS)) {
                player.sendBlockChange(clicked.getLocation(), Material.BEDROCK, (byte) 0);
            }
        }
    }

    @EventHandler
    public void onPlayerLeave(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (!isAllowedToReceive(player)) return;

        TeamPreset team = user.getTeam();

        Arena arena = user.getArena();

        if (!arena.isState(RoomState.PLAYING)) return;

        Map map = arena.getMap();

        // Está fora do Gladiator, dar vitória para outro time
        if (map.getArea().isOutside(player.getLocation())) {

            TeamPreset winner = arena.getTeamsList().stream().filter(preset -> !preset.equals(team)).findFirst().orElse(null);

            arena.send(user.getColoredName() + "§e saiu do Gladiator.");

            arena.setWinner(winner);

            arena.setState(RoomState.ENDING);

        }
    }

    @EventHandler
    public void onPlayerTrapped(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (isAllowedToReceive(player)) {
            Block obsidian = player.getLocation().add(0, 1, 0).getBlock();

            if (obsidian.getType().equals(Material.OBSIDIAN) && !player.hasMetadata("trapped")) {
                User user = (User) User.of(player.getUniqueId());

                if (user.inCombat()) {
                    Player suffocate = user.getCombat().getTarget();

                    player.setMetadata("trapped", new FixedMetadataValue(Practice.getInstance(), true));

                    player.sendTitle(new Title(
                            "§4§lSE FODEU", "§4Você foi sufocado por " + suffocate.getName() + "!",
                            0, 60, 50
                    ));

                    suffocate.sendTitle(new Title(
                            "§6§lSUPREMO", "§6Você sufocou " + player.getName() + "!",
                            0, 60, 50
                    ));

                    player.getWorld().strikeLightningEffect(player.getLocation());
                }
            }
        }
    }
}
