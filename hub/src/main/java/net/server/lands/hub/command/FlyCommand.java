package net.server.lands.hub.command;

import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.entity.Player;

public class FlyCommand implements CommandInheritor {

    @Command(name = "fly", aliases = {"voar"}, group = GroupType.PRO)
    public void fly(BukkitCommandContext context) {
        Player player = context.getPlayer();

        player.setFlying(!player.isFlying());

        player.sendMessage(player.isFlying()
                ? "§aVocê ativou o seu modo de voo."
                : "§cVocê desativou o seu modo de voo.");
    }
}
