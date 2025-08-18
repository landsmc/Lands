package br.lands.dev.hub.user;

import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.hub.host.Host;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.member.type.hub.HubMember;
import br.lands.dev.hub.Hub;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

@Getter
@Setter
@ToString
public class User extends UserModel {

    private final HubMember member;
    private ArcadeRoute routeBuilder;
    private Host host;

    private boolean visiblePlayers = true;

    public User(HubMember member) {
        super(member.getId(), PlayerState.PLAYING);

        this.member = member;
    }

    @Override
    public void handle() {
        Player player = getAccount().player();

        if (player != null) {
            Sidebar sidebar = new Sidebar(player, Constant.SERVER_TITLE);
            sidebar.setAnimated(true);
            setSidebar(sidebar);
            host.join(this);
            CollectibleOperator.load(player);
            if (getAccount().isVip()) {
                player.setAllowFlight(true);
                player.setFlying(true);
            }
        }
    }
}
