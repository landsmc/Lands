package br.lands.dev.authentication.user;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.authentication.menu.CaptchaMenu;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.member.type.auth.AuthMember;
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
            Account account = getAccount();

            Sidebar sidebar = new Sidebar(player, "§b§lAUTH");

            sidebar.clear();
            sidebar.blankRow();

            boolean pendent = !member.hasRegistration();

            sidebar.addRow("info", "§7" + (pendent ? "Este é o início de sua" : "Bem-vindo de volta,"));
            sidebar.addRow("info2", pendent ? "§7jornada no " + Constant.SERVER_NAME + "." : "§f" + account.getName());

            sidebar.blankRow();
            sidebar.addRow("info3", "§a" + (pendent ? "Crie uma conta para" : "Faça login para ter"));
            sidebar.addRow("info4", "§a" + (pendent ? "jogar no servidor" : "acesso ao servidor") + ".");

            sidebar.blankRow();
            sidebar.addWebsiteRow();

            sidebar.display();
            TagHandler.updateTag(player);

            Engine.getExecutor().runTask(() -> new CaptchaMenu(player).build(), 10L);

            account.send("§eResolva a verificação de segurança para acessar o servidor.");

        }
    }

    public long getEndTime() {
        return startTime + TimeUnit.SECONDS.toMillis(20);
    }

    public void resetTime() {
        this.startTime = System.currentTimeMillis();
    }
}
