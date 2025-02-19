package net.server.lands.hub.user;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.hub.Hub;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.arcade.route.join.ArcadeJoin;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.user.UserModel;
import net.server.lands.engine.profile.member.Member;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class User extends UserModel {

    private boolean visiblePlayers = true;

    public User(UUID id) {
        super(id, PlayerState.PLAYING);
    }

    @Override
    public void handle() {
        Player player = getProfile().player();

        if (player != null) {
            setSidebar(new Sidebar(player, Constant.SERVER_TITLE));

            Hub.getLoader().getArchitect().join(player);
        }
    }

    public <T extends Member> T getMember(Class<T> generic) {
        return Engine.getMemberController().of(getProfile().getId(), generic);
    }
}
