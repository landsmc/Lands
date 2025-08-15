package br.lands.dev.event.command;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class DieCommand implements CommandInheritor {

    @Command(name = "setdie", group = GroupType.MOD_PLUS, onlyPlayer = true)
    public void setDieCommand(BukkitCommandContext context) {
        String[] args = context.getArgs();
        Player player = context.getPlayer();
        if (args.length < 1) {
            player.sendMessage("§6Uso do §a/" + context.getLabel() + "§6:");
            player.sendMessage("§e/" + context.getLabel() + " enable - §bAtivar o modo de morte normal");
            player.sendMessage("§e/" + context.getLabel() + " disable - §bAtivar para spawnar no local definido");
            player.sendMessage("§e/" + context.getLabel() + " setspawn - §bDefinir o spawn de morte");
            return;
        }

        ArgumentType argumentType = ArgumentType.getByName(args[0]);
        if (argumentType == null) {
            player.sendMessage("§cO argumento especificado não foi encontrado.");
            return;
        }

        ArgumentType.Argument argument = argumentType.getArgument();
        if (argument == null) {
            player.sendMessage("§cNenhum executor foi encontrado para este argumento.");
            return;
        }

        argument.execute(context);
    }

    @Getter
    @RequiredArgsConstructor
    public enum ArgumentType {

        ENABLE("enable", context -> {
            Player player = context.getPlayer();
            Game game = Event.getGame();
            if (game != null) {
                game.setDie(true);
                player.sendMessage("§aVocê habilitou o sistema de morte normal.");
            }
        }),
        DISABLE("disable", context -> {
            Player player = context.getPlayer();
            Game game = Event.getGame();
            if (game != null) {
                game.setDie(false);
                player.sendMessage("§aVocê desabilitou o sistema de morte normal, agora os jogadores irão nascer no ponto de spawn definido.");
            }
        }),
        SETSPAWN("setspawn", context -> {
            Player player = context.getPlayer();
            Game game = Event.getGame();
            if (game != null) {
                game.setDieLocation(player.getLocation().clone());
                player.sendMessage("§aVocê definiu o ponto de spawn de morte com sucesso.");
            }
        }),
        ;

        private final String arg;
        private final Argument argument;

        public static ArgumentType getByName(String name) {
            return Arrays.stream(values()).filter(a -> a.getArg().equalsIgnoreCase(name)).findFirst().orElse(null);
        }

        public interface Argument {
            void execute(BukkitCommandContext context);
        }
    }
}
