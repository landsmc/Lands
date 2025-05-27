package br.lands.dev.arcade.user;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.member.type.pvp.PvPMember;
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
        Player player = getAccount().player();

        if (getArena() != null) {
            setSidebar(new Sidebar(player, "§b§l" + getArena().getArcade().getName().toUpperCase()));

            getArena().onEnter(player);
        }
    }

    public Arcade getArcade() {
        return getArena().getArcade();
    }

}
