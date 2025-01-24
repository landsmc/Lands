package br.minecraft.nord.engine.proxy.command.structure;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.command.CommandContext;
import br.minecraft.nord.engine.command.CommandHandler;
import br.minecraft.nord.engine.command.CommandInheritor;
import br.minecraft.nord.engine.command.annotation.Command;
import br.minecraft.nord.engine.command.annotation.Completer;
import br.minecraft.nord.engine.proxy.ProxyEngine;
import br.minecraft.nord.engine.proxy.command.structure.annotation.ProxyCommand;
import br.minecraft.nord.engine.util.Util;
import br.minecraft.nord.engine.util.list.loader.ClassLoader;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

@RequiredArgsConstructor
public class ProxyCommandHandler implements CommandHandler {

    private final ProxyEngine engine;

    @Getter
    private final static Map<String, Map.Entry<Method, Object>> commandCache = new HashMap<>(),
            completerCache = new HashMap<>();

    @Override
    public void handle(String commandDir) {
        Instant start = Instant.now();

        int success = 0;

        Engine.getLogger().info("[CommandHandler] Registrando comandos...");

        for (Class<?> commandClass : ClassLoader.getClassesForPackage(engine, commandDir)) {
            if (CommandInheritor.class.isAssignableFrom(commandClass)) {
                try {
                    CommandInheritor inheritor = (CommandInheritor) commandClass.newInstance();

                    loadInheritor(inheritor);

                    for (Method method : commandClass.getMethods()) {
                        if (method.isAnnotationPresent(Command.class) || method.isAnnotationPresent(Completer.class))
                            success++;
                    }

                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "[CommandHandler] Erro ao registrar o comando " + commandClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            Engine.getLogger().info("[CommandHandler] Registro de comandos concluído. (Total: " + success + " em " + Util.formatInstant(start) + ")");
        else
            Engine.getLogger().warning("[CommandHandler] Não foi possível registrar os comandos.");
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
                    handleCommand(alias, method, inheritor);

                handleCommand(command.name(), method, inheritor);
            }

            // Registrando @Completer
            else if (method.isAnnotationPresent(Completer.class)) {
                if (method.getParameterCount() != 1 || !CommandContext.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    Engine.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o completer " + method.getName() + ". Argumentos inesperados!");
                    continue;
                }

                if (method.getReturnType() != List.class) {
                    Engine.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o completer " + method.getName() + ". Tipo de retorno não é List!");
                    continue;
                }

                Completer completer = method.getAnnotation(Completer.class);

                for (String subCommand : completer.subCommands())
                    handleCompleter(subCommand, method, inheritor);

                handleCompleter(completer.name(), method, inheritor);
            }
        }
    }

    protected void handleCommand(String label, Method method, Object object) {
        Map.Entry<Method, Object> entry = new AbstractMap.SimpleEntry<>(method, object);

        commandCache.put(label.toLowerCase(), entry);

        String commandLabel = label.replace(".", ",").split(",")[0].toLowerCase();

        engine.getProxy().getPluginManager().registerCommand(engine, new ProxyCommand(commandLabel));
    }

    protected void handleCompleter(String label, Method method, Object object) {
        completerCache.put(label.toLowerCase(), new AbstractMap.SimpleEntry<>(method, object));
    }
}
