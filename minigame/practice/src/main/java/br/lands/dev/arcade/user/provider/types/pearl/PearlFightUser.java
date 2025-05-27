package br.lands.dev.arcade.user.provider.types.pearl;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.member.type.practice.PracticeMember;

@Getter
@Setter
@ToString
public class PearlFightUser extends User {

    private int lives = 3;

    public PearlFightUser(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        super(member, arena, state, route);
    }

    @Override
    public void reset() {
        super.reset();

        lives = 3;
    }

    public boolean died() {
        return lives <= 1;
    }
}
