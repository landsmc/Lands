package br.lands.dev.authentication.command;

import br.lands.dev.authentication.user.User;
import br.lands.dev.authentication.util.ArgonUtil;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.member.type.auth.AuthMember;
import br.lands.dev.engine.server.enums.ServerType;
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

        user.getAccount().redirectTo(ServerType.HUB);

        player.sendMessage("§aVocê se autenticou com sucesso.");
    }
}
