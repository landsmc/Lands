package br.lands.dev.authentication.command;

import br.lands.dev.authentication.user.User;
import br.lands.dev.authentication.util.ArgonUtil;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.member.type.auth.AuthMember;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.entity.Player;

public class RegisterCommand implements CommandInheritor {

    @Command(name = "register", aliases = {"registrar"})
    public void register(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        AuthMember member = user.getMember();

        if (member.hasRegistration()) {
            player.sendMessage("§cUse /login <senha> para se autenticar.");
            return;
        }

        if (!user.isLocked()) {
            player.sendMessage("§cVocê já se autenticou no servidor.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length <= 1) {
            player.sendMessage("§cUso: /" + context.getLabel() + " <senha> <confirmar-senha>.");
            return;
        }

        String password = args[0],
                confirmPassword = args[1];

        if (password.length() < 2) {
            player.sendMessage("§cA sua senha precisa ter pelo menos 2 caractéres.");
            return;
        }

        if (!password.equalsIgnoreCase(confirmPassword)) {
            player.sendMessage("§cAs senhas não coincidem, tente novamente.");
            return;
        }

        user.setLocked(false);

        member.setPassword(ArgonUtil.generateHash(password));

        user.getAccount().redirectTo(ServerType.HUB);

        player.sendMessage("§aVocê se cadastrou com sucesso.");
    }
}
