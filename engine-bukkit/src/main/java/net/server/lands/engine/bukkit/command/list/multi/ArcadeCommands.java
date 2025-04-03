package net.server.lands.engine.bukkit.command.list.multi;

import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.service.menu.arcade.edit.ArcadeEditMenu;
import net.server.lands.engine.bukkit.service.menu.arcade.edit.ArcadeEditSelectorMenu;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import org.bukkit.entity.Player;

public class ArcadeCommands implements CommandInheritor {

    @Command(name = "menueditor", aliases = {"med"})
    public void menuEditor(BukkitCommandContext context) {
        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            new ArcadeEditSelectorMenu(player, null).build();
            return;
        }

        ArcadeType arcade = ArcadeType.fromName(args[0]);

        if (arcade == null) {
            player.sendMessage("§cO modo solicitado não foi encontrado.");
            return;
        }

        if (!arcade.hasFlag(ArcadeFlag.MENU_CUSTOM)) {
            player.sendMessage("§cO modo não possui inventário customizável.");
            return;
        }

        new ArcadeEditMenu(player, arcade, null).build();
    }
}
