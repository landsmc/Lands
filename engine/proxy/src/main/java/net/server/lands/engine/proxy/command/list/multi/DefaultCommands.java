package net.server.lands.engine.proxy.command.list.multi;

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.util.Util;

public class DefaultCommands implements CommandInheritor {

    @Command(name = "ping", aliases = {"ms"})
    public void ping(ProxyCommandContext context) {
        ProxiedPlayer player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            player.sendMessage(TextComponent.fromLegacyText("§eO seu ping atual é de §b" + Util.formatNumber(player.getPing()) + "ms§e!"));
            return;
        }

        ProxiedPlayer target = context.getPlayer(args[0]);

        if (target == null) {
            player.sendMessage(TextComponent.fromLegacyText(TARGET_NOT_FOUND));
            return;
        }

        if (player.equals(target)) {
            player.sendMessage(TextComponent.fromLegacyText("§eO seu ping atual é de §b" + Util.formatNumber(player.getPing()) + "ms§e!"));
            return;
        }

        player.sendMessage(TextComponent.fromLegacyText("§eO ping do jogador §b" + target.getName() + "§e é de §b" + Util.formatNumber(target.getPing()) + "ms§e!"));
    }

}
