package br.lands.dev.engine.bukkit.command.list.multi;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.menu.account.stats.StatsMenu;
import br.lands.dev.engine.bukkit.menu.account.toggle.ToggleMenu;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.entity.Player;

public class AccountCommands implements CommandInheritor {

    @Command(name = "prefs", aliases = {"preferencias"})
    public void prefs(BukkitCommandContext context) {
        new ToggleMenu(context.getAccount(), null).build();
    }

    @Command(name = "stats", aliases = {"estatisticas"})
    public void stats(BukkitCommandContext context) {
        Account account = context.getAccount();

        if (account.inServer(ServerType.EVENT)) {
            account.send("§cVocê não pode usar este comando no evento.");
            return;
        }

        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            new StatsMenu(player, player.getUniqueId(), null).build();
            return;
        }

        if (!account.isVip()) {
            account.send("§cVocê não pode visualizar a estatística de outros jogadores!",
                    "§cAdquira o rank " + GroupType.APEX.getColoredName() + "§c ou superior em: §e" + Constant.SERVER_STORE);
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        if (!target.getToggle().isViewStatsEnabled() && !account.hasGroup(GroupType.ADMIN)) {
            account.send("§cO jogador '" + target.getNickname() + "' não está com as estatísticas visíveis.");
            return;
        }

        new StatsMenu(player, target.getId(), null).build();
    }
}
