package net.server.lands.arcade.user.provider;

import net.server.lands.arcade.Practice;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.util.list.loader.ClassLoader;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class UserProvider {

    @SuppressWarnings("unchecked")
    private static final List<Class<? extends User>> USER_CLASSES = ClassLoader.getClassesForPackage(
                    Practice.getInstance(), Constant.SOURCE_DIR + ".arcade.user.provider.types")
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

    public static void handle(Arcade arcade, PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        Class<? extends User> user = of(arcade);

        if (user == null) {
            handleDefault(member, arena, state, route);
            return;
        }

        try {
            Constructor<? extends User> build = user.getConstructor(PracticeMember.class, Arena.class, PlayerState.class, ArcadeRoute.class);

            build.newInstance(member, arena, state, route);
        } catch (NoSuchMethodException e) {
            Engine.getLogger().log(Level.SEVERE, "Construtor não esperado para a classe: " + user.getSimpleName(), e);

            handleDefault(member, arena, state, route);
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro inesperado ao construir usuário para " + member.getId(), e);

            handleDefault(member, arena, state, route);
        }
    }

    private static void handleDefault(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        new User(member, arena, state, route);
    }
}
