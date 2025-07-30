package br.lands.dev.hub.command;

import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.entity.Player;

public class FlyCommand implements CommandInheritor {

    @Command(name = "fly", aliases = {"voar"}, group = GroupType.APEX)
    public void fly(BukkitCommandContext context) {
        Player player = context.getPlayer();

        player.setFlying(!player.isFlying());

        player.sendMessage(player.isFlying()
                ? "§aVocê ativou o seu modo de voo."
                : "§cVocê desativou o seu modo de voo.");
    }
}
