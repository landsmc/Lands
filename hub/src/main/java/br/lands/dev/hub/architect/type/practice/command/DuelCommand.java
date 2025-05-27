package br.lands.dev.hub.architect.type.practice.command;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.backend.database.type.redis.message.list.arcade.ArcadeDuelMessage;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.TimeUtil;
import br.lands.dev.hub.architect.type.practice.duel.DuelInvite;
import br.lands.dev.hub.architect.type.practice.menu.PracticeModeMenu;
import br.lands.dev.hub.user.User;
import org.bukkit.entity.Player;

public class DuelCommand implements CommandInheritor {

    @Command(name = "duel", aliases = {"duelar"}, server = ServerType.HUB_PRACTICE)
    public void duel(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        String[] args = context.getArgs();

        if (args.length == 0) {
            player.sendMessage("§cUso: /" + context.getLabel() + " <jogador> <modo> (id-mapa)");
            return;
        }

        User target = (User) User.of(args[0]);

        if (target == null) {
            player.sendMessage(TARGET_NOT_FOUND);
            return;
        }

        // Abrir o menu caso só queira ver a lista de jogos
        if (args.length == 1) {
            new PracticeModeMenu(player, target).build();
            return;
        }

        Account account = target.getAccount();

        ArcadeType arcade = ArcadeType.fromName(args[1]);

        if (arcade == null) {
            player.sendMessage("§cO jogo solicitado não foi encontrado.");
            return;
        }

        DuelInvite invite = DuelInvite.of(player.getUniqueId(), account.getId());

        if (invite != null) {
            player.sendMessage("§cAguarde " + TimeUtil.formatCooldown(invite.getExpiresAt()) + " para desafiar '" + account.getNickname() + "' novamente.");
            return;
        }

        invite = new DuelInvite(
                player.getUniqueId(),
                account.getId(),
                arcade
        );

        if (args.length > 2) {

            if (!Util.isNumber(args[2])) {
                player.sendMessage("§cO ID do mapa precisa ser um número.");
                return;
            }

            int mapId = Integer.parseInt(args[2]);

            if (mapId < 0) {
                player.sendMessage("§cO ID do mapa não pode ser menor que zero.");
                return;
            }

            invite.setMapId(mapId);
        }

        invite.save();

        player.sendMessage("§aVocê desafiou '" + account.getNickname() + "' para um duelo de '" + arcade.getFullName() + "'.");

        TextComponent message = new TextComponent("\n");

        TextComponent accept = new TextComponent("§a§lCLIQUE AQUI");
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/duelaccept " + player.getName()));

        message.addExtra(user.getAccount().getColoredName() + "§e desafiou você para um duelo de '§6" + arcade.getFullName() + "§e'.");
        message.addExtra("\n");
        message.addExtra(accept);
        message.addExtra("§e para aceitar.");
        message.addExtra("\n");

        account.send(message);
    }

    @Command(name = "duelaccept", server = ServerType.HUB_PRACTICE)
    public void duelAccept(BukkitCommandContext context) {
        User user = (User) User.of(context.getSender().getId());

        Account account = user.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " <jogador>.");
            return;
        }

        User target = (User) User.of(args[0]);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        Account targetAccount = target.getAccount();

        DuelInvite invite = DuelInvite.of(targetAccount.getId(), account.getId());

        if (invite == null) {
            account.send("§cVocê não recebeu um convite para duelar contra '" + targetAccount.getNickname() + "'.");
            return;
        }

        DuelInvite.remove(targetAccount.getId(), account.getId());

        ArcadeRoute route = ArcadeRoute.builder()
                .arcade(invite.getArcade())
                .slot(invite.getArcade().getSlot())
                .state(PlayerState.PLAYING)
                .build();

        if (invite.hasMap())
            route.setMapId(invite.getMapId());

        new ArcadeDuelMessage(targetAccount.getId(), account.getId(), route).submit();
    }
}
