package net.server.lands.authentication.command;

import net.server.lands.authentication.user.User;
import net.server.lands.authentication.util.ArgonUtil;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.member.type.auth.AuthMember;
import net.server.lands.engine.server.enums.ServerType;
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

        user.getProfile().redirectTo(ServerType.HUB);

        player.sendMessage("§aVocê se cadastrou com sucesso.");
    }
}
