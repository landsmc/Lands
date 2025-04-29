package net.server.lands.engine.bukkit.command.list.multi;

import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.bukkit.menu.arcade.edit.ArcadeEditMenu;
import net.server.lands.engine.bukkit.menu.arcade.edit.ArcadeEditSelectorMenu;
import net.server.lands.engine.bukkit.menu.arcade.type.bedwars.quick.share.ShareMenu;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.share.FavoriteItemShare;
import net.server.lands.engine.util.list.Validator;
import org.bukkit.entity.Player;

import java.util.UUID;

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

    @Command(name = "share")
    public void shareBedWars(BukkitCommandContext context) {
        Profile profile = context.getProfile();

        String[] args = context.getArgs();

        if (args.length == 0) {
            profile.send("§cUso: /" + context.getLabel() + " (id).");
            return;
        }

        if (!Validator.isValidUUID(args[0])) {
            profile.send("§cO ID informado não é válido.");
            return;
        }

        UUID uuid = UUID.fromString(args[0]);

        Profile target = context.getProfile(uuid);

        if (target == null) {
            profile.send(TARGET_NOT_FOUND);
            return;
        }

        FavoriteItemShare share = FavoriteItemShare.of(target.getId(), profile.getId());

        if (share == null) {
            profile.send("§cO jogador " + target.getNickname() + " não compartilhou os seus favoritos com você.");
            return;
        }

        new ShareMenu(context.getPlayer(), share).build();
    }
}
