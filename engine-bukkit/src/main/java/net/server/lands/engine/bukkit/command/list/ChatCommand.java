package net.server.lands.engine.bukkit.command.list;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.metadata.group.type.GroupType;

public class ChatCommand implements CommandInheritor {

    @Command(name = "chat.clear", aliases = {"cc"}, group = GroupType.MOD_PLUS, onlyPlayer = false)
    public void chatClear(BukkitCommandContext context) {

        for (int i = 0; i < 100; i++)
            Engine.getProfileController().send("");

        Engine.getProfileController().send("§aO chat global foi limpo.");
    }
}
