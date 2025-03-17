package net.server.lands.arcade.game.list.simulator.kit.list;

import net.server.lands.arcade.game.list.simulator.kit.Kit;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;

public class None extends Kit {

    public None() {
        super("Nenhum", Item.of(Material.BARRIER), -1, "§7Não há habilidades.");
    }
}
