package br.lands.dev.engine.bukkit.command.list.multi;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.util.list.serialization.Serialization;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashSet;

import static br.lands.dev.engine.util.Util.formatDouble;

public class DevCommands implements CommandInheritor {

    @Command(name = "sinv", group = GroupType.ADMIN)
    public void serializeInv(BukkitCommandContext context) {
        Player player = context.getPlayer();

        player.sendMessage("§aInventário serializado!");

        Engine.getLogger().info(Serialization.serializeInventoryOfPlayer(player));
    }

    @Command(name = "iunb", group = GroupType.ADMIN)
    public void itemUnbreakable(BukkitCommandContext context) {
        Player player = context.getPlayer();

        ItemStack hand = player.getItemInHand();

        if (hand == null || hand.getType().equals(Material.AIR)) {
            player.sendMessage("§cVocê não está segurando nenhum item.");
            return;
        }

        ItemMeta meta = hand.getItemMeta();

        meta.spigot().setUnbreakable(true);
        hand.setItemMeta(meta);

        player.setItemInHand(hand);
        player.sendMessage("§aO item " + hand.getType().name() + " se tornou inquebrável.");
    }

    @Command(
            name = "cmloc",
            aliases = {"cm"},
            group = GroupType.MOD_PLUS
    )
    public void customLocation(BukkitCommandContext context) {
        Player player = context.getPlayer();

        Location location = player.getLocation();

        String[] args = context.getArgs();

        TextComponent message = new TextComponent(String.format("§8[§aX: §f%s §aY: §f%s §aZ: §f%s §aYaw: §f%s §aPitch: §f%s§8]",
                formatDouble(location.getX()), formatDouble(location.getY()), formatDouble(location.getZ()), formatDouble(location.getYaw()),
                formatDouble(location.getPitch())));

        if (args.length == 0) {
            player.sendMessage(message);
            return;
        }

        String name = args[0];

        String jsonFormat = "{ \"name\": \"%s\", \"x\": %s, \"y\": %s, \"z\": %s, \"yaw\": %s, \"pitch\": %s" + " }";

        TextComponent copy = new TextComponent(" §6§lCOPIAR JSON");

        copy.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText("Clique para copiar o Json.")));
        copy.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, String.format(jsonFormat,
                name, formatDouble(location.getX()), formatDouble(location.getY()), formatDouble(location.getZ()), formatDouble(location.getYaw()),
                formatDouble(location.getPitch()))));

        message.addExtra(copy);

        player.sendMessage(message);
    }

    @Command(
            name = "vblock",
            aliases = {"vb"},
            group = GroupType.MOD_PLUS
    )
    public void visionBlockLocation(BukkitCommandContext context) {
        Player player = context.getPlayer();

        Block viewBlock = player.getTargetBlock((HashSet<Material>) null, 5);

        if (viewBlock == null || viewBlock.isEmpty()) {
            player.sendMessage("§cVocê não está olhando para nenhum bloco.");
            return;
        }

        Location location = viewBlock.getLocation();

        BlockFace face = viewBlock.getFace(viewBlock);

        String[] args = context.getArgs();

        TextComponent message = new TextComponent("§aTipo de bloco: §f" + viewBlock.getType());

        message.addExtra("\n");

        message.addExtra("§aLocalização: §f%s, %s, %s, %s, %s"
                .formatted(
                        formatDouble(location.getX()),
                        formatDouble(location.getY()),
                        formatDouble(location.getZ()),
                        formatDouble(location.getYaw()),
                        formatDouble(location.getPitch())
                ));

        if (args.length == 0) {
            player.sendMessage(message);
            return;
        }

        String name = args[0];

        String jsonFormat = "{ \"name\": \"%s\", \"x\": %s, \"y\": %s, \"z\": %s, \"yaw\": %s, \"pitch\": %s }";

        TextComponent copy = new TextComponent(" §eClique para copiar.");

        copy.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText("§7Copie.")));
        copy.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, jsonFormat.formatted(
                formatDouble(location.getX()),
                formatDouble(location.getY()),
                formatDouble(location.getZ()),
                formatDouble(location.getYaw()),
                formatDouble(location.getPitch())
        )));

        message.addExtra(copy);

        player.sendMessage(message);
    }
}
