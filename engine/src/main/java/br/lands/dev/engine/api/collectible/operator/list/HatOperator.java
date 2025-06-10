package br.lands.dev.engine.api.collectible.operator.list;

import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.hat.HatCollectible;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class HatOperator extends CollectibleOperator {

    public HatOperator(Player host, HatCollectible collectible) {
        super(host, CollectibleCategory.HAT);

        setCategoriesWithConflict(List.of(CollectibleCategory.EMOTION, CollectibleCategory.BANNER));

        handle(collectible);
    }

    public void handle(Collectible collectible) {
        if (getHost() != null) {
            HatCollectible hat = (HatCollectible) collectible;

            getHost().getInventory().setHelmet(hat.component());
            getHost().updateInventory();

            setCollectible(collectible);
        }
    }

    @Override
    public void cancel() {
        if (getHost() != null) {
            getHost().getInventory().setHelmet(null);
            getHost().updateInventory();
        }
    }
}
