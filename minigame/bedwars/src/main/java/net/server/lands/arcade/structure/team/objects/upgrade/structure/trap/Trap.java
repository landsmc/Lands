package net.server.lands.arcade.structure.team.objects.upgrade.structure.trap;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.structure.team.objects.upgrade.structure.trap.enums.TrapCategory;
import net.server.lands.arcade.structure.team.objects.upgrade.structure.trap.enums.TrapType;
import net.server.lands.engine.api.item.Item;
import org.bukkit.entity.Player;

import java.util.List;

@Getter
@AllArgsConstructor
public class Trap {

    private final TrapType type;
    private final TrapCategory category;

    public void execute(Player executor, Team team) {
        type.getAction().execute(executor, team);
    }

    public String getName() {
        return type.getName();
    }

    public Item getIcon() {
        return type.getIcon();
    }

    public int getCost() {
        return type.getCost();
    }

    public List<String> getDescription() {
        return type.getDescription();
    }

    public int id() {
        return category.ordinal() + 1;
    }
}
