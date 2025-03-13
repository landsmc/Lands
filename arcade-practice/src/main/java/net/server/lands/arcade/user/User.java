package net.server.lands.arcade.user;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.user.UserModel;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import org.bukkit.entity.Player;

@Getter
@Setter
public class User extends UserModel {

    private final PracticeMember member;

    private Arena arena;
    private TeamPreset team;

    public User(PracticeMember member, PlayerState state) {
        super(member.getId(), state);

        this.member = member;
    }

    @Override
    public void handle() {
        Player player = getProfile().player();

        if (arena != null) {
            setSidebar(new Sidebar(player, "§6§l" + Engine.getServerType().name()));

            arena.onEnter(player);
        }
    }

    public Arcade getArcade() {
        return (Arcade) arena.getArcade();
    }
}
