package br.lands.dev.arcade.command;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class DevCommand implements CommandInheritor {

    @Command(name = "gabriaum")
    public void gabriaumCommand(BukkitCommandContext commandContext) {
        Player player = commandContext.getPlayer();
        if (!player.getUniqueId().equals(UUID.fromString("2705fc73-2b50-4653-acc6-c94cc0698494"))) {
            player.sendMessage("§cComando não encontrado.");
            return;
        }

        User user = (User) User.of(player.getUniqueId());
        if (user == null) {
            player.sendMessage("§cVocê não está em uma partida.");
            return;
        }

        Arena arena = user.getArena();
        if (arena == null) {
            player.sendMessage("§cVocê não está em uma partida.");
            return;
        }

        arena.setDevMode(true);
        arena.setState(RoomState.PLAYING);
        arena.send("§4§lAVISO§c A partida foi iniciada no modo de desenvolvimento.");
    }

    @Command(name = "removelives")
    public void removeLivesCommand(BukkitCommandContext commandContext) {
        Player player = commandContext.getPlayer();
        if (!player.getUniqueId().equals(UUID.fromString("2705fc73-2b50-4653-acc6-c94cc0698494"))) {
            player.sendMessage("§cComando não encontrado.");
            return;
        }

        String[] args = commandContext.getArgs();
        if (args.length < 2) {
            player.sendMessage("§6Uso do §a/" + commandContext.getLabel() + "§6:");
            player.sendMessage("§e/" + commandContext.getLabel() + " <jogador> <quantidade>");
            return;
        }

        Player targetPlayer = Bukkit.getPlayer(args[0]);
        if (targetPlayer == null) {
            player.sendMessage("§cJogador não encontrado.");
            return;
        }

        User target = (User) User.of(targetPlayer.getUniqueId());
        if (target == null) {
            player.sendMessage("§cO jogador não está em uma partida.");
            return;
        }

        Arena arena = target.getArena();
        if (arena == null) {
            player.sendMessage("§cO jogador não está em uma partida.");
            return;
        }

        int livesToRemove;
        try {
            livesToRemove = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cQuantidade inválida. Use um número inteiro.");
            return;
        }

        if (livesToRemove < 0) {
            player.sendMessage("§cA quantidade de vidas a remover não pode ser negativa.");
            return;
        }

        if (livesToRemove > target.getLives())
            livesToRemove = target.getLives();

        target.setLives(target.getLives() - livesToRemove);
        arena.getArcade().updateTeamStyleAll(arena);
        player.sendMessage("§aVocê removeu §e" + livesToRemove + "§a vidas do jogador §e" + targetPlayer.getName() + "§a.");
    }
}
