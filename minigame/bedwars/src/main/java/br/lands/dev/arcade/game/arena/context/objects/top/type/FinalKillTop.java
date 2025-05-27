package br.lands.dev.arcade.game.arena.context.objects.top.type;

import br.lands.dev.arcade.game.arena.context.objects.top.Top;
import br.lands.dev.arcade.game.arena.context.objects.top.enums.TopType;
import br.lands.dev.arcade.user.User;

public class FinalKillTop extends Top {

    public FinalKillTop() {
        super(TopType.FINAL_KILL);
    }

    @Override
    public int getStatistic(User user) {
        return user.getContext().getFinalKill();
    }
}
