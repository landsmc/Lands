package net.server.lands.engine.command;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;

import java.util.ArrayList;
import java.util.List;

/**
 * Herda todos os comandos disponíveis.
 */
public interface CommandInheritor {

    String TARGET_NOT_FOUND = Constant.TARGET_NOT_FOUND,
            SAME_SENDER = "§cVocê não pode executar o comando em si mesmo.";

    default void log(String message) {
        Engine.getProfileController()
                .list(profile -> profile.isStaffer() && profile.getToggle().isCommandLogsEnabled())
                .forEach(profile -> profile.send("§7[" + message + "]"));
    }

    default void broadcast(String... messages) {
        Engine.getProfileController().send(messages);
    }

    default List<String> getNameCompleterList(CommandContext context, List<String> nameList) {
        String[] args = context.getArgs();

        List<String> list = new ArrayList<>();

        if (args.length > 0 && !args[0].isEmpty()) {
            String playerName = args[0].toLowerCase();

            for (String name : nameList) {
                if (name.toLowerCase().startsWith(playerName))
                    list.add(name);
            }

        } else
            list.addAll(nameList);

        return list;
    }

}
