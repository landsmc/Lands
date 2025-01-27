package br.com.nord.engine.bukkit.command.list.multi;

import br.com.nord.engine.bukkit.command.structure.BukkitCommandContext;
import br.com.nord.engine.bukkit.menu.server.report.ReportsMenu;
import br.com.nord.engine.command.CommandInheritor;
import br.com.nord.engine.command.annotation.Command;
import br.com.nord.engine.profile.metadata.group.type.GroupType;

public class ModeratorCommands implements CommandInheritor {

    @Command(name = "reports", aliases = {"reportlist"}, group = GroupType.CREATOR_PLUS)
    public void reports(BukkitCommandContext context) {
        new ReportsMenu(context.getPlayer()).handle();
    }
}
