package net.server.lands.arcade.game.arena.context.objects.top.type;

import net.server.lands.arcade.game.arena.context.objects.top.Top;
import net.server.lands.arcade.game.arena.context.objects.top.enums.TopType;
import net.server.lands.arcade.user.User;

public class BedDestructionTop extends Top {

    public BedDestructionTop() {
        super(TopType.BED_DESTRUCTION);
    }

    @Override
    public int getStatistic(User user) {
        return user.getContext().getBedDestruction();
    }
}
