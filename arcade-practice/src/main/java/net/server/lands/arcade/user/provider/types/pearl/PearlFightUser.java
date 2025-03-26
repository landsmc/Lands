package net.server.lands.arcade.user.provider.types.pearl;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;

@Getter
@Setter
public class PearlFightUser extends User {

    private int lives = 3;

    public PearlFightUser(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        super(member, arena, state, route);
    }

    public boolean died() {
        return lives <= 1;
    }
}
