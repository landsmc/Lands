package net.server.lands.authentication.user;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.authentication.menu.CaptchaMenu;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.auth.AuthMember;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class User extends UserModel {

    private final AuthMember member;

    private boolean captcha = true, locked = true;

    private int totalAttempts = 3;
    private long startTime = System.currentTimeMillis();

    public User(AuthMember member) {
        super(member.getId(), PlayerState.PLAYING);

        this.member = member;
    }

    @Override
    public void handle() {
        Player player = getPlayer();

        if (player != null) {
            Profile profile = getProfile();

            Sidebar sidebar = new Sidebar(player, "§b§lAUTH");

            sidebar.clear();
            sidebar.blankRow();

            boolean pendent = !member.hasRegistration();

            sidebar.addRow("info", "§7" + (pendent ? "Este é o início de sua" : "Bem-vindo de volta,"));
            sidebar.addRow("info2", pendent ? "§7jornada no " + Constant.SERVER_NAME + "." : "§f" + profile.getName());

            sidebar.blankRow();
            sidebar.addRow("info3", "§a" + (pendent ? "Crie uma conta para" : "Faça login para ter"));
            sidebar.addRow("info4", "§a" + (pendent ? "jogar no servidor" : "acesso ao servidor") + ".");

            sidebar.blankRow();
            sidebar.addWebsiteRow();

            sidebar.display();
            TagHandler.updateTag(player);

            Engine.getExecutor().runTask(() -> new CaptchaMenu(player).build(), 10L);

            profile.send("§eResolva a verificação de segurança para acessar o servidor.");

        }
    }

    public long getEndTime() {
        return startTime + TimeUnit.SECONDS.toMillis(20);
    }

    public void resetTime() {
        this.startTime = System.currentTimeMillis();
    }
}
