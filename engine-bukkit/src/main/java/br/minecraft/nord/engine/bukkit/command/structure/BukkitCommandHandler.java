package br.minecraft.nord.engine.bukkit.command.structure;

import lombok.Getter;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.bukkit.BukkitEngine;
import br.minecraft.nord.engine.bukkit.command.structure.annotation.BukkitCommand;
import br.minecraft.nord.engine.bukkit.command.structure.annotation.BukkitCompleter;
import br.minecraft.nord.engine.command.CommandContext;
import br.minecraft.nord.engine.command.CommandHandler;
import br.minecraft.nord.engine.command.CommandInheritor;
import br.minecraft.nord.engine.command.annotation.Command;
import br.minecraft.nord.engine.command.annotation.Completer;
import br.minecraft.nord.engine.profile.metadata.group.type.GroupType;
import br.minecraft.nord.engine.util.Util;
import br.minecraft.nord.engine.util.list.loader.ClassLoader;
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

    private final BukkitEngine pylon;

    private final CommandMap map;

    private Map<String, org.bukkit.command.Command> knownCommands;

    @SuppressWarnings("unchecked")
    public BukkitCommandHandler(BukkitEngine pylon) {
        this.pylon = pylon;

        this.map = pylon.getServer().getCommandMap();

        try {
            Field field = map.getClass().getDeclaredField("knownCommands");
            field.setAccessible(true);

            knownCommands = (HashMap<String, org.bukkit.command.Command>) field.get(map);
        } catch (Exception e) {
            pylon.getLogger().log(Level.SEVERE, "Erro ao tentar acessar os comandos conhecidos!", e);
        }
    }

    @Override
    public void handle(String commandDir) {
        Instant now = Instant.now();

        int success = 0;

        pylon.getLogger().info("[CommandHandler] Registrando comandos...");

        for (Class<?> commandClass : ClassLoader.getClassesForPackage(pylon, commandDir)) {
            if (CommandInheritor.class.isAssignableFrom(commandClass)) {
                try {
                    CommandInheritor inheritor = (CommandInheritor) commandClass.newInstance();

                    loadInheritor(inheritor);

                    for (Method method : commandClass.getMethods()) {
                        if (method.isAnnotationPresent(Command.class))
                            success++;
                    }
                } catch (Exception e) {
                    pylon.getLogger().log(Level.WARNING, "[CommandHandler] Erro ao tentar registrar o comando " + commandClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            pylon.getLogger().info("[CommandHandler] Registro de comandos concluído. (Total de comandos registrados: " + success + " em " + Util.formatInstant(now) + ")");
        else
            pylon.getLogger().info("[CommandHandler] Não há comandos para registrar.");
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

        org.bukkit.command.Command existingCommand = map.getCommand(commandLabel);

        if (existingCommand == null) {
            BukkitCommand cmd = new BukkitCommand(pylon, commandLabel, command.group());
            map.register(commandLabel, cmd);
        } else if (existingCommand instanceof BukkitCommand) {
            ((BukkitCommand) existingCommand).setGroup(command.group());
        }
    }

    private void handleCompleter(String label, Method method, CommandInheritor inheritor) {
        if (label == null || method == null || inheritor == null) {
            Engine.getLogger().log(Level.SEVERE, "[CommandHandler] Argumentos inválidos ao registrar o comando!");
            return;
        }

        String commandLabel = label.split("\\.")[0].toLowerCase();

        if (map.getCommand(commandLabel) == null) {
            org.bukkit.command.Command command = new BukkitCommand(pylon, commandLabel, GroupType.DEFAULT);

            knownCommands.put(commandLabel, command);
        }

        if (map.getCommand(commandLabel) instanceof BukkitCommand) {
            BukkitCommand command = (BukkitCommand) map.getCommand(commandLabel);

            if (command.getCompleter() == null) {
                command.setCompleter(new BukkitCompleter());
            }

            command.getCompleter().add(label, method, inheritor);
        }

        if (map.getCommand(commandLabel) instanceof PluginCommand) {
            try {
                org.bukkit.command.Command command = map.getCommand(commandLabel);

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
                    pylon.getLogger().info("[CommandHandler] Não foi possível registrar o completer " + method.getName()
                            + ". Um completer já está registrado para esse comando!");
                }

            } catch (Exception e) {
                pylon.getLogger().log(Level.WARNING, "[CommandHandler] Não foi possível registrar o completador...", e);
            }
        }
    }
}
