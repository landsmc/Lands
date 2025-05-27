package br.lands.dev.arcade.game.list.simulator.kit.list;

import br.lands.dev.arcade.game.list.simulator.kit.Kit;
import br.lands.dev.engine.api.item.Item;
import org.bukkit.Material;

public class None extends Kit {

    public None() {
        super("Nenhum", Item.of(Material.BARRIER), -1, "§7Não há habilidades.");
    }
}
