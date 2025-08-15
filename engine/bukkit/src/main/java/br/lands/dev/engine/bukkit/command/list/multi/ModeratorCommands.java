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

import java.util.Arrays;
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

    @Command(
            name = "smite",
            group = GroupType.MOD_PLUS,
            onlyPlayer = false
    )
    public void smite(BukkitCommandContext context) {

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
            sender.send("§cVocê não pode jogar trovões em um jogador superior a você.");
            return;
        }

        Player bukkit = target.player();

        for (int i = 0; i < 7; i++)
            bukkit.getWorld().strikeLightningEffect(bukkit.getLocation());

        sender.send("§aVocê jogou diversos raios no jogador %s.".formatted(bukkit.getName()));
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

        GameMode mode = getGameMode(args[0]);

        if (mode == null) {
            player.sendMessage("§cO modo solicitado não foi encontrado.");
            return;
        }

        String name = mode.name();

        if (args.length == 1) {

            if (player.getGameMode().equals(mode)) {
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

            if (target.getGameMode().equals(mode)) {
                player.sendMessage("§cO jogador " + target.getName() + " já está no modo " + name + "!");
                return;
            }

            target.setGameMode(mode);

            target.sendMessage("§eO seu modo foi alterado para " + name + " por " + player.getName());
            player.sendMessage("§eVocê alterou o modo de " + target.getName() + " para " + name);

            log(player.getName() + " alterou o modo de " + target.getName() + " para " + name);

        }
    }

    private GameMode getGameMode(String input) {
        if (multiEqualsIgnoreCase(input, "0", "s", "survival"))
            return GameMode.SURVIVAL;
        if (multiEqualsIgnoreCase(input, "1", "c", "creative"))
            return GameMode.CREATIVE;
        if (multiEqualsIgnoreCase(input, "2", "a", "adventure"))
            return GameMode.ADVENTURE;
        if (multiEqualsIgnoreCase(input, "3", "sp", "spectator"))
            return GameMode.SPECTATOR;
        return null;
    }

    public boolean multiEqualsIgnoreCase(String input, String... values) {
        for (String value : values) {
            if (input.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    @Command(name = "teleport", aliases = {"tp"}, group = GroupType.TRIAL, onlyPlayer = false)
    public void teleport(BukkitCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();
        String label = "/" + context.getLabel();

        if (args.length == 0) {
            sender.send("§cUso do " + label + ":",
                    "§c* " + label + " (jogador/mundo)",
                    "§c* " + label + " (x) (y) (z)",
                    "§c* " + label + " (jogador) (jogador)",
                    "§c* " + label + " (jogador) (x) (y) (z)");
            return;
        }

        Player targetPlayer = null;

        if (sender.isPlayer())
            targetPlayer = context.getPlayer();

        if (args.length >= 2) {
            Player potentialPlayer = context.getPlayer(args[0]);
            if (potentialPlayer != null) {
                targetPlayer = potentialPlayer;

                args = Arrays.copyOfRange(args, 1, args.length);
            }
        }

        if (targetPlayer == null) {
            sender.send("§cVocê precisa ser um jogador ou especificar um jogador válido.");
            return;
        }

        if (args.length == 1) {
            World world = Bukkit.getWorld(args[0]);

            if (world != null) {
                targetPlayer.teleport(world.getSpawnLocation());
                sender.send("§a" + targetPlayer.getName() + " foi teleportado para o mundo " + world.getName() + "!");
                log(sender.getName() + " teleportou " + targetPlayer.getName() + " para o mundo " + world.getName());
                return;
            }

            Player destinationPlayer = context.getPlayer(args[0]);

            if (destinationPlayer != null) {
                targetPlayer.teleport(destinationPlayer);
                sender.send("§a" + targetPlayer.getName() + " foi teleportado até " + destinationPlayer.getName() + "!");
                log(sender.getName() + " teleportou " + targetPlayer.getName() + " até " + destinationPlayer.getName());
                return;
            }

            sender.send("§cJogador ou mundo não encontrado.");
            return;
        }

        if (args.length == 3) {
            try {
                double posX = Double.parseDouble(args[0]);
                double posY = Double.parseDouble(args[1]);
                double posZ = Double.parseDouble(args[2]);

                Location location = new Location(
                        targetPlayer.getWorld(),
                        posX, posY, posZ,
                        targetPlayer.getLocation().getYaw(),
                        targetPlayer.getLocation().getPitch()
                );

                targetPlayer.teleport(location);

                sender.send(String.format(
                        "§a%s foi teleportado para (X: %.2f, Y: %.2f, Z: %.2f)",
                        targetPlayer.getName(), posX, posY, posZ
                ));

                log(String.format("%s teleportou %s para (X: %.2f, Y: %.2f, Z: %.2f)",
                        sender.getName(), targetPlayer.getName(), posX, posY, posZ));
            } catch (NumberFormatException e) {
                sender.send("§cCoordenadas inválidas.");
            }
            return;
        }

        sender.send("§cUso do " + label + ":",
                "§c* " + label + " (jogador/mundo)",
                "§c* " + label + " (x) (y) (z)",
                "§c* " + label + " (jogador) (jogador)",
                "§c* " + label + " (jogador) (x) (y) (z)");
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
                player.getInventory().clear();
                player.getInventory().setArmorContents(null);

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

        target.getInventory().clear();
        target.getInventory().setArmorContents(null);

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
        Player player = context.getPlayer();
        String[] args = context.getArgs();
        if (args.length >= 1) {
            String argument = args[0].toLowerCase();
            Account account = context.getAccount();
            if (account != null) {
                boolean value = argument.equalsIgnoreCase("on");
                if (account.getToggle().isSeeVanishUsers() == value) {
                    player.sendMessage("§cVocê já está " + (value ? "vendo" : "escondendo") + " os jogadores que estão no vanish.");
                    return;
                }

                account.getToggle().setSeeVanishUsers(value);
                account.updateToggle(account.getToggle());
                player.sendMessage("§aVocê agora está " + (value ? "vendo" : "escondendo") + " os jogadores que estão no vanish.");
            }

            return;
        }

        VanishHandler.handle(context.getPlayer());
    }
}
