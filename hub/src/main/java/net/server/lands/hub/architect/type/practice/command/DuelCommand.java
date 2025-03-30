package net.server.lands.hub.architect.type.practice.command;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.backend.database.type.redis.message.list.arcade.ArcadeDuelMessage;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.TimeUtil;
import net.server.lands.hub.architect.type.practice.duel.DuelInvite;
import net.server.lands.hub.architect.type.practice.menu.PracticeModeMenu;
import net.server.lands.hub.user.User;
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

        Profile profile = target.getProfile();

        ArcadeType arcade = ArcadeType.fromName(args[1]);

        if (arcade == null) {
            player.sendMessage("§cO jogo solicitado não foi encontrado.");
            return;
        }

        DuelInvite invite = DuelInvite.of(player.getUniqueId(), profile.getId());

        if (invite != null) {
            player.sendMessage("§cAguarde " + TimeUtil.formatCooldown(invite.getExpiresAt()) + " para desafiar '" + profile.getNickname() + "' novamente.");
            return;
        }

        invite = new DuelInvite(
                player.getUniqueId(),
                profile.getId(),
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

        player.sendMessage("§aVocê desafiou '" + profile.getNickname() + "' para um duelo de '" + arcade.getFullName() + "'.");

        TextComponent message = new TextComponent("\n");

        TextComponent accept = new TextComponent("§a§lCLIQUE AQUI");
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/duelaccept " + player.getName()));

        message.addExtra(user.getProfile().getColoredName() + "§e desafiou você para um duelo de '§6" + arcade.getFullName() + "§e'.");
        message.addExtra("\n");
        message.addExtra(accept);
        message.addExtra("§e para aceitar.");
        message.addExtra("\n");

        profile.send(message);
    }

    @Command(name = "duelaccept", server = ServerType.HUB_PRACTICE)
    public void duelAccept(BukkitCommandContext context) {
        User user = (User) User.of(context.getSender().getId());

        Profile profile = user.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getLabel() + " <jogador>.");
            return;
        }

        User target = (User) User.of(args[0]);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        Profile targetProfile = target.getProfile();

        DuelInvite invite = DuelInvite.of(targetProfile.getId(), profile.getId());

        if (invite == null) {
            profile.send("§cVocê não recebeu um convite para duelar contra '" + targetProfile.getNickname() + "'.");
            return;
        }

        DuelInvite.remove(targetProfile.getId(), profile.getId());

        ArcadeRoute route = ArcadeRoute.builder()
                .arcade(invite.getArcade())
                .slot(invite.getArcade().getSlot())
                .state(PlayerState.PLAYING)
                .build();

        if (invite.hasMap())
            route.setMapId(invite.getMapId());

        new ArcadeDuelMessage(targetProfile.getId(), profile.getId(), route).submit();
    }
}
