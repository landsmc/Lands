package net.server.lands.engine.bukkit.command.structure.annotation;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Completer;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.lang.reflect.Method;
import java.util.*;
import java.util.logging.Level;

public class BukkitCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        Profile profile = Engine.getProfileController().of(sender.getName());
        if (profile == null) return Collections.emptyList();

        Map<String, Map.Entry<Method, Object>> cache = BukkitCommandHandler.getCompleterCache();

        for (int i = args.length; i >= 0; i--) {
            String commandLabel = label.toLowerCase() + (i > 0 ? "." + String.join(".", Arrays.copyOf(args, i)).toLowerCase() : "");

            if (cache.containsKey(commandLabel)) {
                Map.Entry<Method, Object> entry = cache.get(commandLabel);
                Method method = entry.getKey();
                Object instance = entry.getValue();

                Completer completer = method.getAnnotation(Completer.class);
                if (completer == null) {
                    Engine.getLogger().severe("[Command] Não foi possível encontrar o Completer \"" + commandLabel + "\".");
                    return Collections.emptyList();
                }

                if (!completer.permission().isEmpty()) {
                    if (!profile.hasPermission(completer.permission()) && !profile.hasGroup(completer.group())) {
                        return Collections.emptyList();
                    }
                } else if (!completer.group().equals(GroupType.DEFAULT)) {
                    if (!profile.hasGroup(completer.group())) {
                        return Collections.emptyList();
                    }
                }

                try {
                    Object result = method.invoke(instance, new BukkitCommandContext(sender, args, label, commandLabel.split("\\.").length - 1));

                    if (result instanceof List<?>) {
                        return (List<String>) result;
                    } else {
                        Engine.getLogger().warning("[Command] O método Completer de " + commandLabel + " não retornou um List<String>.");
                    }
                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "[Command] Erro ao executar Completer de " + commandLabel, e);
                }
            }
        }
        return Collections.emptyList();
    }

    public void add(String label, Method method, CommandInheritor inheritor) {
        BukkitCommandHandler.getCompleterCache().putIfAbsent(label, new AbstractMap.SimpleEntry<>(method, inheritor));
    }
}