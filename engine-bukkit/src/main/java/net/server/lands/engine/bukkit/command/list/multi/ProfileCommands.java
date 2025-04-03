package net.server.lands.engine.bukkit.command.list.multi;

import net.server.lands.engine.Constant;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.service.menu.profile.stats.StatsMenu;
import net.server.lands.engine.bukkit.service.menu.profile.toggle.ToggleMenu;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.entity.Player;

public class ProfileCommands implements CommandInheritor {

    @Command(name = "prefs", aliases = {"preferencias"})
    public void prefs(BukkitCommandContext context) {
        new ToggleMenu(context.getProfile(), null).build();
    }

    @Command(name = "stats", aliases = {"estatisticas"})
    public void stats(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            new StatsMenu(player, player.getUniqueId(), null).build();
            return;
        }

        if (!profile.isVip()) {
            profile.send("§cVocê não pode visualizar a estatística de outros jogadores!",
                    "§cAdquira o rank " + GroupType.PRO.getColoredName() + "§c ou superior em: §e" + Constant.SERVER_STORE);
            return;
        }

        Profile target = context.getProfile(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        if (!target.getToggle().isViewStatsEnabled() && !profile.hasGroup(GroupType.ADMIN)) {
            profile.send("§cO jogador '" + target.getNickname() + "' não está com as estatísticas visíveis.");
            return;
        }

        new StatsMenu(player, target.getId(), null).build();
    }
}
