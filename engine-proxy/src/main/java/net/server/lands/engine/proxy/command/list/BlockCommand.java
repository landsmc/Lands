package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.block.Block;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;

public class BlockCommand implements CommandInheritor {

    @Command(name = "block", aliases = {"bloquear"})
    public void block(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            profile.send("§cUso do" + label + ":",
                    "§c* " + label + " (jogador)",
                    "§c* " + label + " list");
            return;
        }

        if (args[0].equalsIgnoreCase("list")) {
            StringBuilder info = new StringBuilder("§aUsuários bloqueados: ");

            int index = 1;
            boolean end = false;
            for (Block block : profile.getBlocks()) {
                if (index >= profile.getBlocks().size()) end = true;

                info.append("§f").append(block.getName()).append(end ? "." : ", ");

                index++;
            }

            profile.send(info.toString());
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        if (profile.equals(target)) {
            profile.send(SAME_SENDER);
            return;
        }

        if (profile.hasBlock(target.getId())) {
            profile.removeBlock(target.getId());

            profile.send("§cVocê desbloqueou o jogador " + target.getNickname() + ".");
        } else {
            profile.addBlock(target.getId());

            profile.send("§aVocê bloqueou o jogador " + target.getNickname() + ".");
        }
    }
}
