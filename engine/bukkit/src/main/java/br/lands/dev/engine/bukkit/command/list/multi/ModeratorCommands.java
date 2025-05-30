package br.lands.dev.engine.bukkit.command.list.multi;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.bukkit.menu.server.report.ReportsMenu;
import br.lands.dev.engine.bukkit.util.protocol.ProtocolHandler;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.CommandSender;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.toggle.Toggle;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import br.lands.dev.engine.util.list.cooldown.CooldownType;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

public class ModeratorCommands implements CommandInheritor {

    @Command(
            name = "build",
            group = GroupType.MOD_PLUS
    )
    public void builder(BukkitCommandContext context) {
        Account account = context.getAccount();

        Toggle toggle = account.getToggle();

        toggle.setBuildEnabled(!toggle.isBuildEnabled());
        account.updateToggle(toggle);

        account.send(
                toggle.isBuildEnabled()
                        ? "§aO modo de construção foi ativado."
                        : "§cO modo de construção foi desativado."
        );
    }

    @Command(
            name = "invsee",
            aliases = {"inv"},
            group = GroupType.TRIAL
    )
    public void invSee(BukkitCommandContext context) {

        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            player.sendMessage("§cUso: /" + context.getLabel() + " <jogador>.");
            return;
        }

        Player target = context.getPlayer(args[0]);

        if (target == null) {
            player.sendMessage(TARGET_NOT_FOUND);
            return;
        }

        if (player.equals(target)) {
            player.sendMessage("§cVocê não pode abrir o seu inventário.");
            return;
        }

        player.openInventory(target.getInventory());
    }

    @Command(
            name = "crash",
            aliases = {"crashar"},
            group = GroupType.MOD_PLUS,
            onlyPlayer = false
    )
    public void crash(BukkitCommandContext context) {

        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sender.send("§cUso: /" + context.getLabel() + " (jogador)");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null || target.player() == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (sender.isPlayer() && !context.getAccount().hasGroup(target.getGroup().getType())) {
            sender.send("§cVocê não pode crashar um jogador superior a você.");
            return;
        }

        ProtocolHandler.crashWithBook(target.player());

        sender.send("§aVocê crashou o jogador " + target.getNickname() + ".");
    }

    @Command(name = "reports", aliases = {"reportlist"}, group = GroupType.PRIME)
    public void reports(BukkitCommandContext context) {
        new ReportsMenu(context.getPlayer()).build();
    }

    @Command(name = "gamemode", aliases = {"gm"}, group = GroupType.PRIME)
    public void gameMode(BukkitCommandContext context) {
        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {
            player.sendMessage(new String[]{
                    "§cUso do /" + context.getLabel() + ":",
                    "§c* /" + context.getLabel() + " (modo)",
                    "§c* /" + context.getLabel() + " (modo) (jogador)"
            });
            return;
        }

        GameMode mode = GameMode.getByObject(args[0]);

        if (mode == null) {
            player.sendMessage("§cO modo solicitado não foi encontrado.");
            return;
        }

        String name = mode.getAliases().get(0);

        if (args.length == 1) {

            if (player.inGameMode(mode)) {
                player.sendMessage("§cVocê já está no modo " + name + "!");
                return;
            }

            player.setGameMode(mode);

            player.sendMessage("§aVocê entrou no modo " + name + ".");

            log(player.getName() + " entrou no modo " + name);
        } else {

            Player target = context.getPlayer(args[1]);

            if (target == null) {
                player.sendMessage(TARGET_NOT_FOUND);
                return;
            }

            if (player.getUniqueId().equals(target.getUniqueId())) {
                player.sendMessage(SAME_SENDER);
                return;
            }

            if (target.inGameMode(mode)) {
                player.sendMessage("§cO jogador " + target.getName() + " já está no modo " + name + "!");
                return;
            }

            target.setGameMode(mode);

            target.sendMessage("§eO seu modo foi alterado para " + name + " por " + player.getName());
            player.sendMessage("§eVocê alterou o modo de " + target.getName() + " para " + name);

            log(player.getName() + " alterou o modo de " + target.getName() + " para " + name);

        }

    }

    @Command(name = "teleport", aliases = {"tp"}, group = GroupType.TRIAL)
    public void teleport(BukkitCommandContext context) {
        Player player = context.getPlayer();

        String[] args = context.getArgs();

        String label = "/" + context.getLabel();

        if (args.length == 0) {
            player.sendMessage(new String[]{
                    "§cUso do " + label + ":",
                    "§c* " + label + " (jogador/mundo)",
                    "§c* " + label + " (x) (y) (z)"
            });

            return;
        }

        if (args.length == 1) {

            World world = Bukkit.getWorld(args[0]);

            if (world == null) {
                Player target = context.getPlayer(args[0]);

                if (target == null) {
                    player.sendMessage("§cO jogador ou mundo não foi encontrado.");
                    return;
                }

                player.teleport(target);

                player.sendMessage("§aVocê foi teleportado até o jogador " + target.getName() + ".");

                log(player.getName() + " se teletransportou até o jogador " + target.getName());
                return;
            }

            player.teleport(world.getSpawnLocation());

            player.sendMessage("§aVocê foi teleportado até o mundo " + world.getName() + "!");

            log(player.getName() + " se teletransportou até o mundo " + world.getName());
            return;
        }

        if (args.length == 2) {
            player.sendMessage("§cUso: " + label + " (x) (y) (z)");
            return;
        }

        double posX = Double.parseDouble(args[0]),
                posY = Double.parseDouble(args[1]),
                posZ = Double.parseDouble(args[2]);

        player.teleport(new Location(
                player.getWorld(), posX, posY, posZ, player.getLocation().getYaw(), player.getLocation().getPitch()));

        player.sendMessage(String.format(
                "§aVocê foi teleportado até as coordenadas (X: %s, Y: %s, Z: %s)",
                posX, posY, posZ));

        log(String.format("%s se teletransportou até as coordenadas (X: %s, Y: %s, Z: %s)",
                player.getName(), posX, posY, posZ));
    }

    @Command(
            name = "clear",
            group = GroupType.PRIME
    )
    public void clear(BukkitCommandContext context) {
        Player player = context.getPlayer();

        String[] args = context.getArgs();

        if (args.length == 0) {

            if (BukkitUtil.isInventoryEmpty(player))
                player.sendMessage("§cO seu inventário já está vázio.");
            else {
                player.clearInventory();

                player.sendMessage("§aO seu inventário foi limpo.");
            }

            return;
        }

        Player target = context.getPlayer(args[0]);

        if (target == null) {
            player.sendMessage(TARGET_NOT_FOUND);
            return;
        }

        if (BukkitUtil.isInventoryEmpty(target)) {
            player.sendMessage("§cO inventário de " + target.getName() + " já está vázio.");
            return;
        }

        target.clearInventory();

        target.sendMessage("§eO seu inventário foi limpo por " + player.getName());

        player.sendMessage("§aVocê limpou o inventário de " + target.getName() + ".");
    }

    @Command(
            name = "tpall",
            aliases = {"teleportall"},
            group = GroupType.PRIME
    )
    public void tpAll(BukkitCommandContext context) {

        Player player = context.getPlayer();

        Account account = context.getAccount();

        if (account.hasCooldown(CooldownType.TELEPORT_ALL)) {
            account.send("§cAguarde " + account.getCooldownTime(CooldownType.TELEPORT_ALL) + " para teleportar todos os jogadores novamente.");
            return;
        }

        ProtocolHandler.handleTeleport(player.getLocation());

        player.sendMessage("§aTodos os jogadores foram puxados até você.");

        if (!account.hasGroup(GroupType.ADMIN))
            account.setCooldown(CooldownType.TELEPORT_ALL, TimeUnit.SECONDS.toMillis(5));
    }

    @Command(
            name = "vanish",
            aliases = {"admin", "v"},
            group = GroupType.PRIME
    )
    public void vanish(BukkitCommandContext context) {
        VanishHandler.handle(context.getPlayer());
    }
}
