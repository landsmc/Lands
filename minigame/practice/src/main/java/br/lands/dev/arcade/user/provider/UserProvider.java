package br.lands.dev.arcade.user.provider;

import br.lands.dev.arcade.Practice;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.member.type.practice.PracticeMember;
import br.lands.dev.engine.util.list.loader.ClassLoader;
import org.bukkit.entity.Player;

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

    public static User copyUser(Player player, Arena arena, User mainUser) {
        Arcade arcade = arena.getArcade();

        Class<? extends User> userClass = of(arcade);

        PracticeMember member = mainUser.getMember();

        PlayerState state = mainUser.getState();
        ArcadeRoute route = mainUser.getRoute();

        if (userClass == null) {
            return handleDefault(member, arena, state, route);
        }

        try {
            Constructor<? extends User> constructor = userClass.getConstructor(PracticeMember.class, Arena.class, PlayerState.class, ArcadeRoute.class);

            User.remove(player.getUniqueId());

            Arena userArena = mainUser.getArena();

            userArena.getPlayers().remove(player);

            User newUser = constructor.newInstance(member, arena, state, route);

            newUser.setArena(arena);
            newUser.setSidebar(new Sidebar(newUser.getPlayer(), "§b§l" + Engine.getServerType().name()));

            return newUser;
        } catch (NoSuchMethodException e) {
            Engine.getLogger().log(Level.SEVERE, "Construtor não esperado para a classe: " + userClass.getSimpleName(), e);
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro inesperado ao construir usuário para " + member.getId(), e);
        }

        return handleDefault(member, arena, state, route);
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

    private static User handleDefault(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        return new User(member, arena, state, route);
    }
}
