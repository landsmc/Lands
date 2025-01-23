package net.minecraft.nord.lobby.user;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.lobby.Hub;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.arcade.route.join.Join;
import net.minecraft.nord.pylon.bukkit.api.sidebar.Sidebar;
import net.minecraft.nord.pylon.bukkit.user.UserModel;
import net.minecraft.nord.pylon.profile.member.Member;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class User extends UserModel {

    private boolean visiblePlayers = true;

    public User(UUID id) {
        super(id, Join.PLAYER);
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
        return Pylon.getMemberController().of(getProfile().getId(), generic);
    }
}
