package br.lands.dev.engine.api.collectible.operator.list;

import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.nms.module.companion.CompanionEntities;
import br.lands.dev.engine.api.collectible.nms.module.companion.CompanionEntity;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.companion.CompanionCollectible;
import org.bukkit.entity.Player;

public class CompanionOperator extends CollectibleOperator {

    private CompanionEntity entity;

    public CompanionOperator(Player host, CompanionCollectible companion) {
        super(host, CollectibleCategory.COMPANION);

        this.handle(companion);
    }

    @Override
    public void handle(Collectible collectible) {
        CompanionCollectible companion = (CompanionCollectible) collectible;

        setCollectible(companion);

        this.entity = CompanionEntities.createForType(companion.getClass(), this);
    }

    @Override
    public void cancel() {
        if (entity != null)
            entity.kill();

        this.entity = null;
    }

    public boolean update() {
        if (getHost() == null || !getHost().isOnline()) {
            cancel();
            return false;
        }

        return true;
    }
}
