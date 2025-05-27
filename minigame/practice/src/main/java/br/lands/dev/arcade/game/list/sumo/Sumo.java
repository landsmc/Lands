package br.lands.dev.arcade.game.list.sumo;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.event.IgnoreEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;

@IgnoreEvent
public class Sumo extends Arcade {

    public Sumo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_SUMO_1V1, mapSource, minRooms, maxRooms);
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (!arena.isReady(player))
            handleDefaultHotbar(player);
        else
            player.clearInventory();
    }

    @EventHandler(ignoreCancelled = true)
    public void onVoid(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (isAllowedToReceive(player)) {
            Arena arena = user.getArena();

            Location to = event.getTo(), spawn = arena.getLocation("spawn");

            /* Está caindo */
            if (to.getY() <= (spawn.getY() - 10) && !player.isOnGround() && arena.isState(RoomState.PLAYING)) {
                arena.getTeamsList()
                        .stream()
                        .filter(team -> !team.equals(user.getTeam()))
                        .findFirst().ifPresent(arena::setWinner);

                arena.send(user.getTeam().getColor() + player.getName() + "§e caiu no void.");

                arena.setState(RoomState.ENDING);

                user.setState(PlayerState.DIED);
                player.teleport(spawn.clone().add(0, 4, 0));
            }
        }
    }
}
