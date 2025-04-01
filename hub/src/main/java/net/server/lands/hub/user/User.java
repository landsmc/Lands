package net.server.lands.hub.user;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.profile.member.type.hub.HubMember;
import net.server.lands.hub.Hub;
import net.server.lands.engine.Constant;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.user.UserModel;
import org.bukkit.entity.Player;

@Getter
@Setter
@ToString
public class User extends UserModel {

    private final HubMember member;

    private boolean visiblePlayers = true;

    public User(HubMember member) {
        super(member.getId(), PlayerState.PLAYING);

        this.member = member;
    }

    @Override
    public void handle() {
        Player player = getProfile().player();

        if (player != null) {
            setSidebar(new Sidebar(player, Constant.SERVER_TITLE));

            Hub.getLoader().getArchitect().join(player);

            Engine.getLogger().info("User of " + player.getName() + ":");
            Engine.getLogger().info(this::toString);
        }
    }
}
