package net.server.lands.engine.controller.list;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.Collectible;
import net.server.lands.engine.api.collectible.CollectibleCategory;
import net.server.lands.engine.api.collectible.nms.NMSContract;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.collectible.type.artifact.ArtifactCollectible;
import net.server.lands.engine.api.collectible.type.balloon.BalloonCollectible;
import net.server.lands.engine.api.collectible.type.banner.BannerCollectible;
import net.server.lands.engine.api.collectible.type.companion.CompanionCollectible;
import net.server.lands.engine.api.collectible.type.companion.type.CompanionType;
import net.server.lands.engine.api.collectible.type.emotion.EmotionCollectible;
import net.server.lands.engine.api.collectible.type.hat.HatCollectible;
import net.server.lands.engine.api.collectible.type.join.JoinCollectible;
import net.server.lands.engine.controller.Controller;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.loader.ClassLoader;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;

public class CollectibleController extends Controller<String, Collectible> {

    @Override
    public void save(Collectible collectible) {
        getCache().put(collectible.getIdentifier(), collectible);
    }

    public void handle(Object instance, String path) {
        Instant now = Instant.now();

        Engine.getLogger().info("Registrando colecionáveis...");

        // Iniciando NMS
        NMSContract.handle();

        List<Class<? extends Collectible>> prohibitedClasses = Arrays.asList(
                Collectible.class, EmotionCollectible.class, BalloonCollectible.class, CompanionCollectible.class, HatCollectible.class, ArtifactCollectible.class,
                BannerCollectible.class, JoinCollectible.class);

        for (Class<?> cosmeticClass : ClassLoader.getClassesForPackage(instance, path)) {
            if (prohibitedClasses.contains(cosmeticClass)) continue;

            if (Collectible.class.isAssignableFrom(cosmeticClass)) {
                try {
                    Collectible collectible = (Collectible) cosmeticClass.newInstance();

                    save(collectible);
                } catch (Exception e) {
                    Engine.getLogger().log(Level.SEVERE, "Não foi possível iniciar o cosmético " + cosmeticClass.getSimpleName(), e);
                }
            }
        }

        /* Caso a parte, cabeças, companheiros... */
        HatCollectible.handle();
        ArtifactCollectible.handle();
        CompanionType.handle();

        if (!getCache().isEmpty())
            Engine.getLogger().info(size() + " colecionáveis foram carregados. (Tempo médio: " + Util.formatInstant(now) + ")");
    }

    public Collectible of(CollectibleCategory category, String name) {
        return list(category).stream().filter(collectible -> collectible != null && collectible.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public List<Collectible> list(CollectibleCategory category) {
        return list(collectible -> collectible.getCategory().equals(category));
    }

    public List<Collectible> list(CollectibleCategory category, CollectibleRarity rarity) {
        return list(collectible -> collectible.getCategory().equals(category) && collectible.getRarity().equals(rarity));
    }
}
