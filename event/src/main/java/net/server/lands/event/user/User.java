package net.server.lands.event.user;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.event.Event;
import net.server.lands.event.game.Game;
import net.server.lands.event.variable.Variable;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class User extends UserModel {

    private int kills = 0;

    public User(UUID id, PlayerState state) {
        super(id, state);
    }

    @Override
    public void handle() {
        Player player = getPlayer();

        if (player != null) {
            setSidebar(new Sidebar(getPlayer(), Variable.GAME_NAME.getValueAs(String.class)));

            Game game = Event.getGame();

            game.handleSidebar(this);
            game.handleHotbar(player);
        }
    }

    @Override
    public void setState(PlayerState state) {
        super.setState(state);

        Player player = getPlayer();

        switch (state) {
            case PLAYING -> player.setFlying(false);
            case VANISH, SPECTATOR -> {
                player.setFlying(true);
                player.setHealth(player.getMaxHealth());
            }
        }
    }

    @Override
    public boolean isSpectator() {
        return isState(PlayerState.SPECTATOR) || isState(PlayerState.VANISH);
    }
}
