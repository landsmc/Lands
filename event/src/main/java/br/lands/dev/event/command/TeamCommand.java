package br.lands.dev.event.command;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPresetType;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.game.state.GameState;
import br.lands.dev.event.game.team.Team;
import br.lands.dev.event.game.team.menu.TeamSelectorMenu;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.stream.Stream;

public class TeamCommand implements CommandInheritor
{

    @Command(
            name = "team",
            aliases = {"time"},
            onlyPlayer = false
    )
    public void team(BukkitCommandContext context)
    {

        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        Game game = Event.getGame();

        if (!game.isState(GameState.WAITING)) {
            sender.send("§cOs times não podem ser manipulados no momento.");
            return;
        }

        if (!game.isTeam()) {
            sender.send("§cOs times não foram ativados neste evento.");
            return;
        }

        if (sender.isPlayer() && !context.getAccount().hasGroup(GroupType.MOD_PLUS)) {

            if (game.isTeamSelect())
                new TeamSelectorMenu(context.getPlayer()).build();

            return;
        } else if (args.length == 0) {

            if (game.isTeamSelect() && sender.isPlayer())
                new TeamSelectorMenu(context.getPlayer()).build();
            else
                TeamArgument.HELP.handle(game, context);

            return;
        }


        TeamArgument argument = TeamArgument.search(args[0]);

        argument.handle(game, context);
    }

    @Getter
    @AllArgsConstructor
    public enum TeamArgument
    {

        HELP("list", null, (game, context) ->
        {

            CommandSender sender = context.getSender();

            String label = "/" + context.getLabel();

            List<TeamArgument> arguments = Stream.of(TeamArgument.values())
                    .filter(arg -> !arg.name().equalsIgnoreCase("HELP") && arg.getUsage() != null)
                    .toList();

            sender.send("§cUso do " + label + ":");

            arguments.forEach(arg -> sender.send("§c* %s %s %s".formatted(label, arg.getName(), arg.getUsage())));

        }),
        CREATE("criar", "<cor>", (game, context) ->
        {

            CommandSender sender = context.getSender();

            String[] args = context.getArgs();

            if (args.length == 1) {
                sender.send("§cUso: /" + context.getLabel() + " criar <cor>.");
                return;
            }

            TeamPresetType type = TeamPresetType.search(args[1]);

            if (type == null) {
                sender.send("§cO time informado não está disponível nas cores de times.");
                return;
            }

            Team team = game.getTeam(type);

            if (team.isUnlocked()) {
                sender.send("§cO Time " + team.getColoredName() + "§c já está desbloqueado.");
                return;
            }

            team.setUnlocked(true);

            sender.send("§aVocê desbloqueou o time " + team.getColoredName() + "§a no evento.");
        }),
        DELETE("remover", "<cor>", (game, context) ->
        {

            CommandSender sender = context.getSender();

            String[] args = context.getArgs();

            if (args.length == 1) {
                sender.send("§cUso: /" + context.getLabel() + " remover <cor>.");
                return;
            }

            TeamPresetType type = TeamPresetType.search(args[1]);

            if (type == null) {
                sender.send("§cO time informado não está disponível nas cores de times.");
                return;
            }

            Team team = game.getTeam(type);

            if (!team.isUnlocked()) {
                sender.send("§cO Time " + team.getColoredName() + "§c não está desbloqueado.");
                return;
            }

            team.setUnlocked(false);

            sender.send("§eVocê bloqueou o time " + team.getColoredName() + "§e no evento.");
        });

        private final String name, usage;
        private final ArgumentExecutor executor;

        public static TeamArgument search(String name)
        {
            return Stream.of(values())
                    .filter(arg -> arg.name().equalsIgnoreCase(name) || arg.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(HELP);
        }

        public void handle(Game game, BukkitCommandContext context)
        {
            this.executor.handle(game, context);
        }

        interface ArgumentExecutor
        {
            void handle(Game game, BukkitCommandContext context);
        }

    }
}
