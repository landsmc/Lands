package br.lands.dev.hub.architect.type.practice.collectible;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.util.list.loader.ClassLoader;
import br.lands.dev.hub.Hub;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public abstract class PracticeCollectible {

    @Getter
    private static final List<PracticeCollectible> collectibles = new ArrayList<>();

    static {
        for (Class<?> collectibleClass : ClassLoader.getClassesForPackage(Hub.getInstance(), Constant.SOURCE_DIR + ".hub.architect.type.practice.collectible.list")) {
            if (PracticeCollectible.class.isAssignableFrom(collectibleClass)) {
                try {
                    PracticeCollectible collectible = (PracticeCollectible) collectibleClass.getDeclaredConstructor().newInstance();

                    collectibles.add(collectible);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static PracticeCollectible random() {
        return collectibles.get(Engine.getRandom().nextInt(collectibles.size()));
    }

    private final String name;
    private final ItemStack item;

    public abstract boolean has(Player player);

    public boolean isCollectibleItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;

        return this.item != null && this.item.isSimilar(item);
    }

}
