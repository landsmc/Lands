package br.lands.dev.engine.bukkit.command.list.multi;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.menu.arcade.edit.ArcadeEditMenu;
import br.lands.dev.engine.bukkit.menu.arcade.edit.ArcadeEditSelectorMenu;
import br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.quick.share.ShareMenu;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.share.FavoriteItemShare;
import br.lands.dev.engine.util.list.Validator;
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
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " (id).");
            return;
        }

        if (!Validator.isValidUUID(args[0])) {
            account.send("§cO ID informado não é válido.");
            return;
        }

        UUID uuid = UUID.fromString(args[0]);

        Account target = context.getAccount(uuid);

        if (target == null) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        FavoriteItemShare share = FavoriteItemShare.of(target.getId(), account.getId());

        if (share == null) {
            account.send("§cO jogador " + target.getNickname() + " não compartilhou os seus favoritos com você.");
            return;
        }

        new ShareMenu(context.getPlayer(), share).build();
    }
}
