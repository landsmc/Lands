package net.server.lands.arcade.user.provider.types.simulator;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.arcade.game.list.simulator.kit.container.KitContainer;
import net.server.lands.arcade.game.list.simulator.kit.list.None;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;

@Getter
@Setter
public class SimulatorUser extends User {

    private Kit kit = KitContainer.of(None.class);

    public SimulatorUser(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        super(member, arena, state, route);
    }

    @Override
    public void reset() {
        super.reset();

        kit = KitContainer.of(None.class);
    }

    public boolean isSelected(Kit kit) {
        return this.kit != null && this.kit.getName().equalsIgnoreCase(kit.getName());
    }

    public boolean isSelected(Class<? extends Kit> kitClass) {
        return this.kit != null && this.kit.getClass().isAssignableFrom(kitClass);
    }
}
