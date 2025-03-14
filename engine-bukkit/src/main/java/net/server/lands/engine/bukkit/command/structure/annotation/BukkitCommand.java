package net.server.lands.engine.bukkit.command.structure.annotation;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

@Getter
@Setter
public class BukkitCommand extends org.bukkit.command.Command {

    private final JavaPlugin plugin;
    private final CommandExecutor executor;

    private BukkitCompleter completer;
    private GroupType group;

    public BukkitCommand(JavaPlugin plugin, String label, GroupType group) {
        super(label);

        this.plugin = plugin;
        this.executor = plugin;

        this.group = group;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        List<String> completions = null;

        try {
            if (completer != null) {
                completions = completer.onTabComplete(sender, this, alias, args);
            }
            if (completions == null && executor instanceof TabCompleter) {
                completions = ((TabCompleter) executor).onTabComplete(sender, this, alias, args);
            }
        } catch (Throwable ex) {
            String commandWithArgs = alias + " " + String.join(" ", args);
            String errorMessage = String.format(
                    "Unhandled exception during tab completion for command '/%s' in plugin %s",
                    commandWithArgs,
                    plugin.getDescription().getFullName()
            );
            throw new CommandException(errorMessage, ex);
        }

        return completions != null ? completions : super.tabComplete(sender, alias, args);
    }

    protected boolean handle(CommandSender sender, String[] args, String label) {
        Map<String, Map.Entry<Method, Object>> cache = BukkitCommandHandler.getCommandCache();

        for (int i = args.length; i >= 0; i--) {
            String commandLabel = buildCommandLabel(label, args, i);

            if (!cache.containsKey(commandLabel)) continue;

            Map.Entry<Method, Object> entry = cache.get(commandLabel);

            Command command = entry.getKey().getAnnotation(Command.class);

            if (command == null) {
                Engine.getLogger().info("Anotação @Command não encontrada.");
                return false;
            }

            if (!canExecuteCommand(sender, command)) return false;

            String realLabel = label.replace(".", " ");
            int subCommandCount = commandLabel.split("\\.").length - 1;

            if (command.runAsync()) {
                CompletableFuture.runAsync(() -> register(entry, sender, args, realLabel, subCommandCount));
            } else {
                register(entry, sender, args, realLabel, subCommandCount);
            }

            return true; // Retorna sucesso ao encontrar o comando
        }

        return false; // Comando não encontrado
    }

    private String buildCommandLabel(String label, String[] args, int length) {
        StringBuilder builder = new StringBuilder(label.toLowerCase());
        for (int x = 0; x < length; x++) {
            builder.append(".").append(args[x].toLowerCase());
        }
        return builder.toString();
    }

    private boolean canExecuteCommand(CommandSender sender, Command command) {
        boolean isPlayer = sender instanceof Player;

        if (isPlayer) {
            Profile profile = Engine.getProfileController().of(sender.getName());

            if (profile == null) {
                sender.sendMessage("§cOcorreu um erro ao carregar os seus dados. Contate um administrador!");
                return false;
            }

            // Verificar staff
            if (command.onlyStaffer() && !profile.isStaffer()) {
                profile.send(Constant.WITHOUT_COMMAND_PERMISSION_MESSAGE);
                return false;
            }

            // Verificar permissões e grupos
            if (!command.permission().isEmpty() && !(profile.hasPermission(command.permission()) || profile.hasGroup(command.group()))) {
                profile.send(Constant.WITHOUT_COMMAND_PERMISSION_MESSAGE);
                return false;
            }

            // Verificar grupo padrão
            if (!command.group().equals(GroupType.DEFAULT) && !profile.hasGroup(command.group())) {
                profile.send(Constant.WITHOUT_COMMAND_PERMISSION_MESSAGE);
                return false;
            }

        } else if (command.onlyPlayer()) {
            sender.sendMessage(Constant.ONLY_PLAYERS_EXECUTE_MESSAGE);
            return false;
        }

        return true;
    }

    protected void register(Map.Entry<Method, Object> mapEntry, CommandSender sender, String[] args, String label, int subCommandCount) {
        try {
            BukkitCommandContext context = new BukkitCommandContext(sender, args, label, subCommandCount);
            mapEntry.getKey().invoke(mapEntry.getValue(), context);
        } catch (Exception e) {
            String commandName = mapEntry.getKey().getName();
            Engine.getLogger().log(Level.WARNING, String.format("[Command] Falha ao executar o comando '%s'", commandName), e);
        }
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!plugin.isEnabled()) return false;

        try {
            return handle(sender, args, label);
        } catch (Throwable exception) {
            sender.sendMessage("§cOcorreu um erro ao tentar executar este comando!");

            plugin.getLogger().log(Level.WARNING, String.format(
                    "Exceção não tratada ao executar o comando '%s' no plugin %s",
                    label, plugin.getDescription().getFullName()), exception);
            return false;
        }
    }
}
