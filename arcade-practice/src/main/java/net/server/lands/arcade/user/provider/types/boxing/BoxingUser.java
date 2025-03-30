package net.server.lands.arcade.user.provider.types.boxing;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;

@Getter
@Setter
public class BoxingUser extends User {

    private int hits = 0, comboSequence = 0;

    public BoxingUser(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        super(member, arena, state, route);
    }

    @Override
    public void reset() {
        super.reset();

        hits = 0;
        comboSequence = 0;
    }

    public boolean hasCombo() {
        return comboSequence > 1;
    }

    public boolean win() {
        return hits >= 100;
    }
}
