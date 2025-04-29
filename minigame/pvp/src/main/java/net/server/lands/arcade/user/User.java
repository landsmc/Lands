package net.server.lands.arcade.user;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import org.bukkit.entity.Player;

@Getter
@Setter
public class User extends UserModel {

    private final PvPMember member;

    private boolean isProtected = true, launcher = false;

    public User(PvPMember member, Arena arena) {
        super(member.getId(), PlayerState.PLAYING);

        this.member = member;

        setArena(arena);
    }

    public Arena getArena() {
        return (Arena) super.getArena();
    }

    @Override
    public void handle() {
        Player player = getProfile().player();

        if (getArena() != null) {
            setSidebar(new Sidebar(player, "§b§l" + getArena().getArcade().getName().toUpperCase()));

            getArena().onEnter(player);
        }
    }

    public Arcade getArcade() {
        return getArena().getArcade();
    }

}
