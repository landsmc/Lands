package net.server.lands.engine.bukkit.command.structure;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.command.structure.annotation.BukkitCommand;
import net.server.lands.engine.bukkit.command.structure.annotation.BukkitCompleter;
import net.server.lands.engine.command.CommandContext;
import net.server.lands.engine.command.CommandHandler;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.loader.ClassLoader;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class BukkitCommandHandler implements CommandHandler {

    // Cache de comandos/completadores
    @Getter
    private final static Map<String, Map.Entry<Method, Object>> commandCache = new HashMap<>(),
            completerCache = new HashMap<>();

    private final BukkitEngine engine;

    private final CommandMap map;

    private Map<String, org.bukkit.command.Command> knownCommands;

    @SuppressWarnings("unchecked")
    public BukkitCommandHandler(BukkitEngine engine) {
        this.engine = engine;

        this.map = engine.getServer().getCommandMap();

        try {
            Field field = map.getClass().getDeclaredField("knownCommands");
            field.setAccessible(true);

            knownCommands = (HashMap<String, org.bukkit.command.Command>) field.get(map);
        } catch (Exception e) {
            engine.getLogger().log(Level.SEVERE, "Erro ao tentar acessar os comandos conhecidos!", e);
        }
    }

    @Override
    public void handle(String commandDir) {
        Instant now = Instant.now();

        int success = 0;

        engine.getLogger().info("[Command] Registrando comandos...");

        for (Class<?> commandClass : ClassLoader.getClassesForPackage(engine, commandDir)) {
            if (CommandInheritor.class.isAssignableFrom(commandClass)) {
                try {
                    CommandInheritor inheritor = (CommandInheritor) commandClass.newInstance();

                    loadInheritor(inheritor);

                    for (Method method : commandClass.getMethods()) {
                        if (method.isAnnotationPresent(Command.class))
                            success++;
                    }
                } catch (Exception e) {
                    engine.getLogger().log(Level.WARNING, "[Command] Erro ao tentar registrar o comando " + commandClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            engine.getLogger().info("[Command] Registro de comandos concluído. (Total de comandos registrados: " + success + " em " + Util.formatInstant(now) + ")");
        else
            engine.getLogger().info("[Command] Não há comandos para registrar.");
    }

    @Override
    public void loadInheritor(CommandInheritor inheritor) {
        for (Method method : inheritor.getClass().getMethods()) {

            // Registrando @Command
            if (method.isAnnotationPresent(Command.class)) {
                if (method.getParameterCount() != 1 || !CommandContext.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    Engine.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o comando " + method.getName() + ". Argumentos inesperados!");
                    continue;
                }

                Command command = method.getAnnotation(Command.class);

                if (command == null) break;

                if (command.server() != ServerType.PROXY && !Engine.getServerType().equals(command.server()))
                    continue;

                for (String alias : command.aliases())
                    handleCommand(alias, method, inheritor, command);

                handleCommand(command.name(), method, inheritor, command);
            }

            // Registrando @Completer
            if (method.isAnnotationPresent(Completer.class)) {
                if (method.getParameterCount() != 1 || !CommandContext.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    Engine.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o completer " + method.getName() + ". Argumentos inesperados!");
                    continue;
                }

                if (method.getReturnType() != List.class) {
                    Engine.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o completer " + method.getName() + ". Tipo de retorno não é List!");
                    continue;
                }

                Completer completer = method.getAnnotation(Completer.class);

                if (completer == null) break;

                for (String subCommand : completer.subCommands())
                    handleCompleter(subCommand, method, inheritor);

                handleCompleter(completer.name(), method, inheritor);
            }
        }
    }

    private void handleCommand(String label, Method method, CommandInheritor inheritor, Command command) {
        if (label == null || method == null || inheritor == null || command == null) {
            Engine.getLogger().log(Level.SEVERE, "[CommandHandler] Argumentos inválidos ao registrar comando.");
            return;
        }

        Map.Entry<Method, Object> entry = new AbstractMap.SimpleEntry<>(method, inheritor);

        commandCache.put(label.toLowerCase(), entry);

        String commandLabel = label.split("\\.")[0].toLowerCase();

        if (map.getCommand(commandLabel) == null) {
            BukkitCommand cmd = new BukkitCommand(engine, commandLabel, command.group());

            map.register(commandLabel, cmd);
        } else if (map.getCommand(commandLabel) instanceof BukkitCommand) {
            BukkitCommand bukkitCommand = (BukkitCommand) map.getCommand(commandLabel);

            if (bukkitCommand != null)
                bukkitCommand.setGroup(command.group());
        }
    }

    private void handleCompleter(String label, Method method , CommandInheritor inheritor) {
        String cmdLabel = label.split("\\.")[0].toLowerCase();

        if (map.getCommand(cmdLabel) == null) {
            org.bukkit.command.Command command = new BukkitCommand(engine, cmdLabel, GroupType.DEFAULT);

            knownCommands.put(cmdLabel, command);
        }

        if (map.getCommand(cmdLabel) instanceof BukkitCommand) {
            BukkitCommand command = (BukkitCommand) map.getCommand(cmdLabel);

            if (command.getCompleter() == null) {
                command.setCompleter(new BukkitCompleter());
            }

            command.getCompleter().add(label, method, inheritor);
        }

        if (map.getCommand(cmdLabel) instanceof PluginCommand) {
            try {
                org.bukkit.command.Command command = map.getCommand(cmdLabel);

                Field field = command.getClass().getDeclaredField("completer");
                field.setAccessible(true);

                if (field.get(command) == null) {
                    BukkitCompleter completer = new BukkitCompleter();

                    completer.add(label, method, inheritor);
                    field.set(command, completer);
                }

                if (field.get(command) instanceof BukkitCompleter) {
                    BukkitCompleter completer = (BukkitCompleter) field.get(command);

                    completer.add(label, method, inheritor);
                } else {
                    Engine.getLogger().info("Não foi possível registrar o completer " + method.getName()
                            + ". Um completer já está registrado para esse comando!");
                }

            } catch (Exception e) {
                Engine.getLogger().log(Level.WARNING, "Não foi possível registrar o completador...", e);
            }
        }
    }

}
