package br.lands.dev.engine.api.collectible.operator.list;

import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;
import org.bukkit.entity.Player;

public class JoinOperator extends CollectibleOperator {

    public JoinOperator(Player host, JoinCollectible join) {
        super(host, CollectibleCategory.JOIN);

        handle(join);
    }

    @Override
    public void handle(Collectible collectible) {
        JoinCollectible join = (JoinCollectible) collectible;

        setCollectible(join);
    }

    @Override
    public void cancel() {}
}
