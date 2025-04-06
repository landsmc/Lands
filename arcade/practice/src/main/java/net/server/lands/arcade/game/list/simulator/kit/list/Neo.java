package net.server.lands.arcade.game.list.simulator.kit.list;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;

public class Neo extends Kit {

    public Neo() {
        super("Neo", Item.of(Material.ARROW), -1, "§7Seja imune ao Anchor", "§7e Ninja.");
    }
}
