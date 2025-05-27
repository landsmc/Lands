package br.lands.dev.arcade.user.provider;

import br.lands.dev.arcade.PvP;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.member.type.pvp.PvPMember;
import br.lands.dev.engine.util.list.loader.ClassLoader;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class UserProvider {

    @SuppressWarnings("unchecked")
    private static final List<Class<? extends User>> USER_CLASSES = ClassLoader.getClassesForPackage(
                    PvP.getInstance(), Constant.SOURCE_DIR + ".arcade.user.provider.types")
            .stream()
            .filter(user -> user != null && User.class.isAssignableFrom(user))
            .map(user -> (Class<? extends User>) user) // Faz o cast para Class<? extends User>
            .collect(Collectors.toList());

    public static Class<? extends User> of(Arcade arcade) {
        return USER_CLASSES.stream()
                .filter(user -> {
                    String name = user.getSimpleName().toLowerCase();

                    return name.startsWith(arcade.getName().toLowerCase()) || name.startsWith(arcade.getType().getName().toLowerCase())
                            || name.startsWith(arcade.getType().getOnlyName().toLowerCase());
                })
                .findFirst()
                .orElse(null);
    }

    public static boolean hasInstance(Arcade arcade) {
        return of(arcade) != null;
    }

    public static boolean isInstance(Arcade arcade, User user) {
        if (!hasInstance(arcade)) return false;

        Class<? extends User> userClass = of(arcade);

        return userClass.isInstance(user);
    }

    public static void handle(Arcade arcade, PvPMember member, Arena arena) {
        Class<? extends User> user = of(arcade);

        if (user == null) {
            handleDefault(member, arena);
            return;
        }

        try {
            Constructor<? extends User> build = user.getConstructor(PvPMember.class, Arena.class);

            build.newInstance(member, arena);
        } catch (NoSuchMethodException e) {
            Engine.getLogger().log(Level.SEVERE, "Construtor não esperado para a classe: " + user.getSimpleName(), e);

            handleDefault(member, arena);
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro inesperado ao construir usuário para " + member.getId(), e);

            handleDefault(member, arena);
        }
    }

    private static void handleDefault(PvPMember member, Arena arena) {
        new User(member, arena);
    }
}
