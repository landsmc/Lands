package br.lands.dev.arcade.game.list.simulator.kit.container;

import lombok.Getter;
import br.lands.dev.arcade.Practice;
import br.lands.dev.arcade.game.list.simulator.kit.Kit;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.util.list.loader.ClassLoader;

import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;

public class KitContainer {

    @Getter
    private static final Set<Kit> kitList = new HashSet<>();

    static {
        for (Class<?> kitClass : ClassLoader.getClassesForPackage(Practice.getInstance(), Constant.SOURCE_DIR + ".arcade.game.list.simulator.kit.list")) {
            if (Kit.class.isAssignableFrom(kitClass)) {
                try {
                    Kit kit = (Kit) kitClass.newInstance();

                    kitList.add(kit);
                } catch (Exception e) {
                    Engine.getLogger().log(Level.SEVERE, "Erro ao registrar o kit " + kitClass.getSimpleName(), e);
                }
            }
        }
    }

    public static Kit of(String name) {
        return kitList.stream().filter(kit -> kit.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public static Kit of(Class<? extends Kit> kitClass) {
        return kitList.stream().filter(kit -> kit.getClass().isAssignableFrom(kitClass)).findFirst().orElse(null);
    }
}
