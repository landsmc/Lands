package net.server.lands.engine.bukkit.service.packet;

import com.comphenix.protocol.ProtocolManager;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.service.packet.objects.*;
import org.bukkit.plugin.Plugin;

public class PacketHandler {

    private static final Plugin plugin = BukkitEngine.getInstance();

    private static final ProtocolManager manager = BukkitEngine.getManager().getProtocol();

    public static void handle() {
        manager.addPacketListener(new CommandTabListPacket(plugin));
        manager.addPacketListener(new NpcInteractPacket(plugin, BukkitEngine.getManager().getNpc()));
        manager.addPacketListener(new HologramInteractPacket(plugin, BukkitEngine.getManager().getHologram()));

        Engine.getLogger().info("Os packets foram iniciados.");
    }
}
