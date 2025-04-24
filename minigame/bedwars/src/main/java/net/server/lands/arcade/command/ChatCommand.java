package net.server.lands.arcade.command;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import org.bukkit.entity.Player;

public class ChatCommand implements CommandInheritor {

    @Command(name = "globalchat", aliases = {"g"})
    public void globalChat(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Arena arena = user.getArena();

        if (!arena.isState(RoomState.PLAYING) || arena.isSlot(Slot.SOLO)) {
            player.sendMessage("§cEste comando está indisponível no momento.");
            return;
        }

        if (!user.isState(PlayerState.PLAYING)) {
            player.sendMessage("§cVocê não pode usar o chat global.");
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
