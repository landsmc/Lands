package net.server.lands.authentication.command;

import net.server.lands.authentication.user.User;
import net.server.lands.authentication.util.ArgonUtil;
import net.server.lands.engine.Constant;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.member.type.auth.AuthMember;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.entity.Player;

public class LoginCommand implements CommandInheritor {

    @Command(name = "login", aliases = {"logar"})
    public void login(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        AuthMember member = user.getMember();

        String[] args = context.getArgs();

        if (!member.hasRegistration()) {
            player.sendMessage(new String[]{
                    "§cA sua conta ainda não foi cadastrada.",
                    "§cUse /register <senha> <confirmar-senha>."
            });
            return;
        }

        if (args.length == 0) {
            player.sendMessage("§cUso: /" + context.getLabel() + " <senha>.");
            return;
        }

        String password = args[0];

        if (!ArgonUtil.checkHash(member.getPassword(), password)) {
            if (user.getTotalAttempts() <= 1) {
                context.getPlayer().kickPlayer(
                        Constant.SERVER_TITLE
                                + "\n\n§cO limite de tentativas foi excedido."
                                + "\n§cAcesse o servidor, e tente novamente!"
                                + "\n\n§cEm caso de problemas, contate: §e" + Constant.SERVER_DISCORD
                );
                return;
            }

            user.setTotalAttempts(user.getTotalAttempts() - 1);
            player.sendMessage("§cVocê digitou a sua senha incorretamente! +" + user.getTotalAttempts() + " tentativa"
                    + (user.getTotalAttempts() > 1 ? "s" : "") + ".");

            return;
        }

        user.setLocked(false);

        user.getProfile().redirectTo(ServerType.HUB);

        player.sendMessage("§aVocê se autenticou com sucesso.");
    }
}
