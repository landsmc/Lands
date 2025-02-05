package net.server.lands.engine.bukkit.service.packet.objects;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers.EntityUseAction;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.api.npc.Npc;
import net.server.lands.engine.bukkit.api.npc.action.Action;
import net.server.lands.engine.bukkit.api.npc.action.NpcAction;
import net.server.lands.engine.bukkit.api.npc.type.client.NpcClient;
import net.server.lands.engine.bukkit.service.manager.list.NpcManager;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class NpcInteractPacket extends PacketAdapter {

    private final NpcManager manager;

    public NpcInteractPacket(Plugin plugin, NpcManager manager) {
        super(plugin, ListenerPriority.NORMAL, PacketType.Play.Client.USE_ENTITY);

        this.manager = manager;
    }

    @Override
    public void onPacketReceiving(PacketEvent event) {
        try {
            Player player = event.getPlayer();
            PacketContainer packet = event.getPacket();

            int entityId = packet.getIntegers().read(0);
            EntityUseAction action = packet.getEntityUseActions().read(0);

            if (action == EntityUseAction.ATTACK || action == EntityUseAction.INTERACT) {
                for (Npc npc : manager.getNPCs()) {
                    if (!npc.isSpawned() || npc.getEntityId() != entityId) continue;

                    if (npc instanceof NpcClient && !((NpcClient) npc).getReceiver().equals(player)) continue;

                    Location loc = player.getLocation();

                    if (loc.distance(npc.getLocation()) < 5) {
                        NpcAction npcAction = npc.getAction();

                        if (npcAction == null) return;

                        player.playSound(Sound.ORB_PICKUP, 2f, 1.5f);

                        Engine.getService().runTask(() -> npcAction.handleAction(player,
                                action.equals(EntityUseAction.ATTACK) ? Action.LEFT : Action.RIGHT));
                    }
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

}