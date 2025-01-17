package net.minecraft.nord.pylon.proxy.command.structure;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.command.CommandContext;
import net.minecraft.nord.pylon.command.CommandHandler;
import net.minecraft.nord.pylon.command.CommandInheritor;
import net.minecraft.nord.pylon.command.annotation.Command;
import net.minecraft.nord.pylon.command.annotation.Completer;
import net.minecraft.nord.pylon.proxy.ProxyPylon;
import net.minecraft.nord.pylon.proxy.command.structure.annotation.ProxyCommand;
import net.minecraft.nord.pylon.util.Util;
import net.minecraft.nord.pylon.util.list.loader.ClassLoader;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

@RequiredArgsConstructor
public class ProxyCommandHandler implements CommandHandler {

    private final ProxyPylon pylon;

    @Getter
    private final static Map<String, Map.Entry<Method, Object>> commandCache = new HashMap<>();

    @Getter
    private final static Map<String, Map.Entry<Method, Object>> completerCache = new HashMap<>();


    @Override
    public void handle(String commandDir) {
        Instant start = Instant.now();

        int success = 0;

        Pylon.getLogger().info("[CommandHandler] Registrando comandos...");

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
                    Pylon.getLogger().log(Level.WARNING, "[CommandHandler] Erro ao registrar o comando " + commandClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            Pylon.getLogger().info("[CommandHandler] Registro de comandos concluído. (Total: " + success + " em " + Util.formatInstant(start) + ")");
        else
            Pylon.getLogger().warning("[CommandHandler] Não foi possível registrar os comandos.");
    }

    @Override
    public void loadInheritor(CommandInheritor inheritor) {
        for (Method method : inheritor.getClass().getMethods()) {

            // Registrando @Command
            if (method.isAnnotationPresent(Command.class)) {
                if (method.getParameterCount() != 1 || !CommandContext.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    Pylon.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o comando " + method.getName() + ". Argumentos inesperados!");
                    continue;
                }

                Command command = method.getAnnotation(Command.class);

                if (command == null) break;

                for (String alias : command.aliases())
                    handleCommand(alias, method, inheritor);

                handleCommand(command.name(), method, inheritor);
            }

            // Registrando @Completer
            if (method.isAnnotationPresent(Completer.class)) {
                if (method.getParameterCount() != 1 || !CommandContext.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    Pylon.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o completer " + method.getName() + ". Argumentos inesperados!");
                    continue;
                }

                if (method.getReturnType() != List.class) {
                    Pylon.getLogger().log(Level.SEVERE, "[CommandHandler] Erro ao registrar o completer " + method.getName() + ". Tipo de retorno não é List!");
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

    protected void handleCommand(String label, Method method, Object object) {
        Map.Entry<Method, Object> entry = new AbstractMap.SimpleEntry<>(method, object);

        commandCache.put(label.toLowerCase(), entry);

        String commandLabel = label.replace(".", ",").split(",")[0].toLowerCase();

        pylon.getProxy().getPluginManager().registerCommand(pylon, new ProxyCommand(commandLabel));
    }

    protected void handleCompleter(String label, Method method, Object object) {
        completerCache.put(label.toLowerCase(), new AbstractMap.SimpleEntry<>(method, object));
    }
}
