package br.lands.dev.arcade.command;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import org.bukkit.entity.Player;

public class ChatCommand implements CommandInheritor {

    @Command(name = "globalchat", aliases = {"g"})
    public void globalChat(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Arena arena = user.getArena();

        if (!user.isState(PlayerState.PLAYING)) {
            player.sendMessage("§cVocê não pode usar o chat global.");
            return;
        }

        if (!arena.isState(RoomState.PLAYING) || arena.isSlot(Slot.SOLO)) {
            player.sendMessage("§cEste comando está indisponível no momento.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length == 0) {
            player.sendMessage("§cUso: /" + context.getLabel() + " (mensagem).");
            return;
        }

        String message = context.getMessage(0, args);

        arena.chat(Arena.ChatType.GLOBAL, user, message);
    }
}
