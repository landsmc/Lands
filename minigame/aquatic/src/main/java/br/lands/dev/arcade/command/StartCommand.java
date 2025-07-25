package br.lands.dev.arcade.command;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.bukkit.util.player.PlayerUtil;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class StartCommand implements CommandInheritor {

    @Command(name = "start", aliases = {"iniciar"}, group = GroupType.MOD_PLUS)
    public void startCommand(BukkitCommandContext context) {
        Player player = context.getPlayer();
        User user = (User) User.of(player.getUniqueId());
        if (user == null) return;

        Arena arena = user.getArena();
        if (arena == null) {
            player.sendMessage("§cVocê não está em uma partida.");
            return;
        }

        arena.setState(RoomState.PLAYING);
        arena.sound(Sound.LEVEL_UP);
        PlayerUtil.handleLifeBar(new ArrayList<>(arena.getUsers().stream().map(UserModel::getPlayer).toList()));
    }
}
