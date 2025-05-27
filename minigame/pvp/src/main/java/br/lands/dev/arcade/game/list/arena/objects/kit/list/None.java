package br.lands.dev.arcade.game.list.arena.objects.kit.list;

import br.lands.dev.arcade.game.list.arena.objects.kit.Kit;
import br.lands.dev.arcade.game.list.arena.objects.kit.enums.KitStyle;
import br.lands.dev.engine.api.item.Item;
import org.bukkit.Material;

import java.util.Collections;

public class None extends Kit {

    public None() {
        super("Nenhum", Item.of(Material.BARRIER), KitStyle.NONE,
                Collections.singletonList("§7Kit sem habilidades."));
    }
}
