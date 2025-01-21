package net.minecraft.nord.pylon.bukkit.command.structure.annotation;

import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.bukkit.command.structure.BukkitCommandContext;
import net.minecraft.nord.pylon.bukkit.command.structure.BukkitCommandHandler;
import net.minecraft.nord.pylon.command.CommandInheritor;
import net.minecraft.nord.pylon.command.annotation.Completer;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.lang.reflect.Method;
import java.util.*;
import java.util.logging.Level;

public class BukkitCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        Profile profile = Pylon.getProfileController().of(sender.getName());

        if (profile == null) return Collections.emptyList();

        Map<String, Map.Entry<Method, Object>> cache = BukkitCommandHandler.getCompleterCache();

        for (int i = args.length; i >= 0; i--) {
            StringBuilder builder = new StringBuilder();

            builder.append(label.toLowerCase());

            for (int x = 0; x < i; x++) {
                if (!args[x].isEmpty())
                    builder.append(".").append(args[x].toLowerCase());
            }

            String commandLabel = builder.toString();

            if (cache.containsKey(commandLabel)) {
                Map.Entry<Method, Object> entry = cache.get(commandLabel);

                Completer completer = entry.getKey().getAnnotation(Completer.class);

                if (completer == null) {
                    Pylon.getLogger().severe("[Command] Não foi possível encontrar o Completer \"" + commandLabel + "\".");
                    return Collections.emptyList();
                }

                if (!completer.permission().isEmpty()) {
                    if (!profile.hasPermission(completer.permission()) && !profile.hasGroup(completer.group()))
                        return Collections.emptyList();

                } else if (!completer.group().equals(GroupType.DEFAULT)) {
                    if (!profile.hasGroup(completer.group()))
                        return Collections.emptyList();
                }

                try {
                    Object result = entry.getKey().invoke(entry.getValue(),
                            new BukkitCommandContext(sender, args, label, commandLabel.split("\\.").length - 1));

                    if (result instanceof List) {
                        @SuppressWarnings("unchecked") // Suprime o aviso de casting
                        List<String> completions = (List<String>) result;

                        return completions;
                    } else {
                        Pylon.getLogger().warning("[Command] O método Completer de " + commandLabel + " não retornou um List<String>.");
                    }

                } catch (Exception e) {
                    Pylon.getLogger().log(Level.WARNING, "[Command] Erro ao implementar Completer de " + commandLabel, e);
                }
            }
        }

        return Collections.emptyList();
    }

    public void add(String label, Method method, CommandInheritor inheritor) {
        BukkitCommandHandler.getCompleterCache().put(label, new AbstractMap.SimpleEntry<>(method, inheritor));
    }
}
