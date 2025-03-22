package net.server.lands.arcade.game.list.arena.objects.kit.list;

import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitStyle;
import net.server.lands.engine.api.item.Item;
import org.bukkit.Material;

import java.util.Collections;

public class None extends Kit {

    public None() {
        super("Nenhum", Item.of(Material.BARRIER), KitStyle.NONE,
                Collections.singletonList("§7Kit sem habilidades."));
    }
}
