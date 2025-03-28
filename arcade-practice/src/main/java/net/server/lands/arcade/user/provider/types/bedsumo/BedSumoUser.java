package net.server.lands.arcade.user.provider.types.bedsumo;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import org.bukkit.Location;

@Getter
@Setter
public class BedSumoUser extends User {

    private Location bed = null;

    private int lives = 3;

    public BedSumoUser(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        super(member, arena, state, route);
    }

    @Override
    public void reset() {
        super.reset();

        bed = null;
        lives = 3;
    }

    public boolean hasBed() {
        return bed != null;
    }

    public boolean died() {
        return lives <= 0 && !hasBed();
    }
}
