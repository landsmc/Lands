package br.lands.dev.arcade.game.list.simulator.kit.list;

import br.lands.dev.arcade.game.list.simulator.kit.Kit;
import br.lands.dev.engine.api.item.Item;
import org.bukkit.Material;

public class Neo extends Kit {

    public Neo() {
        super("Neo", Item.of(Material.ARROW), -1, "§7Seja imune ao Anchor", "§7e Ninja.");
    }
}
