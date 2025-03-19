package net.server.lands.engine.bukkit.command.list.multi;

import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.menu.profile.toggle.ToggleMenu;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;

public class ProfileCommands implements CommandInheritor {

    @Command(name = "prefs", aliases = {"preferencias"})
    public void prefs(BukkitCommandContext context) {
        new ToggleMenu(context.getProfile(), null).build();
    }
}
