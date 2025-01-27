package br.com.nord.hub.user;

import lombok.Getter;
import lombok.Setter;
import br.com.nord.hub.Hub;
import br.com.nord.engine.Constant;
import br.com.nord.engine.Engine;
import br.com.nord.engine.arcade.route.join.ArcadeJoin;
import br.com.nord.engine.bukkit.api.sidebar.Sidebar;
import br.com.nord.engine.bukkit.user.UserModel;
import br.com.nord.engine.profile.member.Member;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class User extends UserModel {

    private boolean visiblePlayers = true;

    public User(UUID id) {
        super(id, ArcadeJoin.PLAYER);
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
