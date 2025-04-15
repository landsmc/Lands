package net.server.lands.arcade.user;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.team.Team;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import org.bukkit.entity.Player;

public class User extends UserModel {

    private final BedMember member;

    private Arena arena;
    private ArcadeRoute route;

    private Team team;

    public User(BedMember member, Arena arena, ArcadeRoute route) {
        super(member.getId(), route.getState());

        this.member = member;
        this.arena = arena;

        this.route = route;
    }

    @Override
    public void handle() {
        Player player = getPlayer();

        if (player != null && arena != null) {
            setSidebar(new Sidebar(player, "§6§l" + Engine.getServerType().getName().toUpperCase()));

            arena.onEnter(player);
        }
    }

    @Override
    public void setState(PlayerState state) {
        super.setState(state);

        Player player = getPlayer();

        switch (state) {
            case PLAYING -> {

            }

            case DIED -> {

            }

            case RESPAWNING -> {

            }
        }
    }

    public Arcade getArcade() {
        return arena.getArcade();
    }
}
