package net.server.lands.arcade.game.arena;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.state.ArenaStateExecutor;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.bukkit.service.user.UserModel;

import java.util.List;
import java.util.stream.Collectors;

public class Arena extends Room {

    public Arena(int id, ArcadeHandler arcade, Map map, Slot slot, RoomType type) {
        super(id, arcade, map, slot, type);
    }

    @Override
    public Arcade getArcade() {
        return (Arcade) super.getArcade();
    }

    @Override
    public void setState(RoomState state) {
        if (isState(state)) return;

        super.setState(state);
        ArenaStateExecutor.handle(this, state);
    }

    @Override
    public boolean canBeCount() {
        return getPlayers().size() >= getMinPlayers();
    }

    public List<User> getUsers() {
        return UserModel.getList().stream()
                .map(model -> (User) model)
                .filter(user -> user != null && getPlayers().stream().anyMatch(player -> user.getProfile().getId().equals(player.getUniqueId()) && user.isPlayer()))
                .collect(Collectors.toList());
    }
}
