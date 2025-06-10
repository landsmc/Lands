package br.lands.dev.engine.api.collectible.operator;

import br.lands.dev.engine.api.collectible.operator.list.*;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.nms.module.companion.CompanionEntities;
import br.lands.dev.engine.api.collectible.type.artifact.ArtifactCollectible;
import br.lands.dev.engine.api.collectible.type.balloon.BalloonCollectible;
import br.lands.dev.engine.api.collectible.type.banner.BannerCollectible;
import br.lands.dev.engine.api.collectible.type.companion.CompanionCollectible;
import br.lands.dev.engine.api.collectible.type.emotion.EmotionCollectible;
import br.lands.dev.engine.api.collectible.type.hat.HatCollectible;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

@Getter
@Setter
public abstract class CollectibleOperator {

    @Getter
    private static final Set<CollectibleOperator> list = new CopyOnWriteArraySet<>();

    private final Player host;
    private final CollectibleCategory category;

    private Collectible collectible;
    private List<CollectibleCategory> categoriesWithConflict;

    public CollectibleOperator(Player host, CollectibleCategory category) {
        this.host = host;
        this.category = category;

        list.add(this);
    }

    public abstract void handle(Collectible collectible);

    public abstract void cancel();

    public void setCollectible(Collectible collectible) {
        this.collectible = collectible;

        HubMember member = Engine.getMemberController().of(host.getUniqueId(), HubMember.class);

        if (member != null)
            member.activateCollectible(collectible);
    }

    public static void load(Player host) {
        HubMember member = Engine.getMemberController().of(host.getUniqueId(), HubMember.class);

        if (member != null) {
            List<String> list = member.getActiveCollectibles();

            for (String id : list) {
                Collectible collectible = Engine.getCollectibleController().of(id);

                if (collectible != null)
                    start(host, collectible);
            }
        }
    }

    public static void start(Player host, Collectible collectible) {
        CollectibleCategory category = collectible.getCategory();

        CollectibleOperator.unloadConflicts(host, category);

        CollectibleOperator operator = CollectibleOperator.of(host, category);

        if (operator != null) {
            operator.cancel();
            operator.handle(collectible);
        } else {
            switch (category) {
                case HAT -> new HatOperator(host, (HatCollectible) collectible);
                case EMOTION -> new EmotionOperator(host, (EmotionCollectible) collectible);
                case BALLOON -> new BalloonOperator(host, (BalloonCollectible) collectible);
                case COMPANION -> new CompanionOperator(host, (CompanionCollectible) collectible);
                case ARTIFACT -> new ArtifactOperator(host, (ArtifactCollectible) collectible);
                case BANNER -> new BannerOperator(host, (BannerCollectible) collectible);
                case JOIN -> new JoinOperator(host, (JoinCollectible) collectible);
            }
        }
    }

    public static List<CollectibleOperator> list(Player host) {
        return list.stream()
                .filter(operator -> operator.getHost().equals(host))
                .collect(Collectors.toList());
    }

    public static CollectibleOperator of(Player host, CollectibleCategory category) {
        return list(host).stream()
                .filter(operator -> operator.getCategory().equals(category))
                .findFirst()
                .orElse(null);
    }

    public static boolean has(Player host, CollectibleCategory category) {
        return of(host, category) != null;
    }

    public static boolean has(Player host, Collectible collectible) {
        return list(host).stream()
                .anyMatch(operator -> operator.getCategory().equals(collectible.getCategory()) && operator.getCollectible() != null && operator.getCollectible().equals(collectible));
    }

    public static void disable(Player host) {
        HubMember member = Engine.getMemberController().of(host.getUniqueId(), HubMember.class);

        if (member == null) return;

        list(host).forEach(operator -> {
            operator.cancel();

            member.removeActiveCollectible(operator.getCollectible());

            list.remove(operator);
        });

        CompanionEntities.removeByOwner(host);
    }

    public static void unload(Player host) {
        list(host).forEach(operator -> {
            operator.cancel();

            list.remove(operator);
        });

        CompanionEntities.removeByOwner(host);
    }

    public static void unload(Player host, CollectibleCategory category) {
        CollectibleOperator operator = of(host, category);

        if (operator != null) {
            operator.cancel();

            HubMember member = Engine.getMemberController().of(host.getUniqueId(), HubMember.class);

            if (member != null)
                member.removeActiveCollectible(operator.getCollectible());

            list.remove(operator);
        }
    }

    public static void remove(Player host, CollectibleCategory category) {
        list.removeIf(operator -> operator.getHost().equals(host) && operator.getCategory().equals(category));
    }

    public static void unloadConflicts(Player host, CollectibleCategory category) {
        list(host).stream().filter(operator -> operator.hasConflict(category)).forEach(operator -> unload(host, operator.getCategory()));
    }

    public boolean hasConflict(CollectibleCategory category) {
        return categoriesWithConflict != null && categoriesWithConflict.contains(category);
    }
}
