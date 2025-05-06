package net.server.lands.engine.bukkit.service.packet.objects;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

public class CommandTabListPacket extends PacketAdapter {

    private List<String> defaultCommands;
    private List<String> staffCommands;

    public CommandTabListPacket(Plugin plugin) {
        super(plugin, ListenerPriority.NORMAL, PacketType.Play.Client.TAB_COMPLETE);

        Engine.getExecutor().runTask(() -> {
            this.defaultCommands = new ArrayList<>(getCommandList());
            this.defaultCommands.addAll(Arrays.asList(
                    "/account", "/reply", "/tell",
                    "/fake", "/nick", "/discord",
                    "/report", "/clan", "/evento",
                    "/party", "/ping"));

            this.defaultCommands.sort(Comparator.comparing(String::toString));

            this.staffCommands = new ArrayList<>(defaultCommands);
            this.staffCommands.addAll(Arrays.asList(
                    "/bc", "/go"));

            this.staffCommands.sort(Comparator.comparing(String::toString));
        }, 20 * 3);
    }

    private List<String> getCommandList() {
        List<String> commandList = new ArrayList<>(BukkitCommandHandler.getCommandCache().keySet());

        // Adicionando "/" no começo de cada elemento da lista e removendo os que contêm um ponto
        Iterator<String> iterator = commandList.iterator();
        while (iterator.hasNext()) {
            String name = iterator.next();

            if (name.contains(".")) {
                iterator.remove();
            } else {
                commandList.set(commandList.indexOf(name), "/" + name);
            }
        }

        return commandList;
    }

    private List<String> filterCommandsByRank(Profile profile, List<String> list) {
        if (list.isEmpty()) return Collections.emptyList();

        Iterator<String> iterator = list.iterator();

        while (iterator.hasNext()) {
            String name = iterator.next().substring(1);

            Map.Entry<Method, Object> entry = BukkitCommandHandler.getCommandCache().get(name);

            if (entry == null) continue;

            Command command = entry.getKey().getAnnotation(Command.class);

            if (command == null) continue;

            if (!profile.hasGroup(command.group()))
                iterator.remove();
        }

        return list;
    }

    private List<String> getPlayerNames(Player player) {
        return Bukkit.getOnlinePlayers().stream()
                .filter(target -> !player.equals(target) && player.inWorld(target.getWorld()))
                .map(Player::getName)
                .collect(Collectors.toList());
    }

    @Override
    public void onPacketReceiving(PacketEvent event) {
        Player player = event.getPlayer();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        String message = event.getPacket().getStrings().read(0);

        List<String> shownCommands = filterCommandsByRank(profile, profile.isStaffer() ? staffCommands : defaultCommands),
                playerNames = getPlayerNames(player);

        shownCommands.sort(Comparator.comparing(String::toString));
        playerNames.sort(Comparator.comparing(String::toString));

        // Verifica se o jogador digitou apenas '/'
        if (!message.isEmpty() && !message.startsWith("/")) {
            event.setCancelled(true);

            List<String> names = new ArrayList<>();

            for (String playerName : playerNames) {
                if (playerName.toLowerCase().startsWith(message))
                    names.add(playerName);
            }

            sendTabCompletePacket(player, names);
            return;
        }

        if (message.equals("/")) {
            event.setCancelled(true);

            sendTabCompletePacket(player, shownCommands);
        } else if (!message.contains(" ")) {
            event.setCancelled(true);

            List<String> commandList = new ArrayList<>();

            for (String command : shownCommands) {
                if (command.toLowerCase().startsWith(message.toLowerCase()))
                    commandList.add(command);
            }

            sendTabCompletePacket(player, commandList);
        }
    }

    private void sendTabCompletePacket(Player player, List<String> shown) {
        try {
            PacketContainer packet = BukkitEngine.getManager().getProtocol().createPacket(PacketType.Play.Server.TAB_COMPLETE);

            packet.getStringArrays().write(0, shown.toArray(new String[0]));

            BukkitEngine.getManager().getProtocol().sendServerPacket(player, packet);
        } catch (Exception e) {
            player.sendMessage("§cOcorreu um erro ao tentar te enviar um packet! ;(");

            e.printStackTrace();
        }
    }
}