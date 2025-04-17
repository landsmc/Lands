package net.server.lands.engine.bukkit.util.breaker.objects;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.BlockPosition;
import com.comphenix.protocol.wrappers.WrappedBlockData;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.service.event.list.block.BlockBreakerReturnEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.logging.Level;

@Getter
@Setter
public class BlockBreak {

    private UUID ownerId;

    private final Location blockLocation;
    private final BlockPosition blockPosition;

    private final int blockId, entityId, totalStages = 10;

    private final long tickInterval;

    private int currentStage = 0;
    private long lastUpdateTime;

    private boolean colored = false;

    public BlockBreak(Location blockLocation, BlockPosition blockPosition, int blockId, int entityId, int durationInSeconds) {
        this.blockLocation = blockLocation;
        this.blockPosition = blockPosition;

        this.blockId = blockId;
        this.entityId = entityId;

        this.tickInterval = (durationInSeconds * 20L) / totalStages;
        this.lastUpdateTime = System.currentTimeMillis();
    }

    public BlockBreak(Location blockLocation, BlockPosition blockPosition, int blockId, int entityId, int durationInSeconds, boolean colored) {
        this(blockLocation, blockPosition, blockId, entityId, durationInSeconds);

        this.colored = colored;
    }

    public Player getOwner() {
        return Bukkit.getPlayer(ownerId);
    }

    public boolean hasOwner() {
        return ownerId != null && getOwner() != null;
    }

    public boolean update() {
        long now = System.currentTimeMillis();
        if (now - lastUpdateTime >= tickInterval * 50) {
            if (currentStage >= totalStages) {
                sendBreakPacket(-1);
                blockLocation.getBlock().setType(Material.AIR);

                new BlockBreakerReturnEvent(this).call();
                return true; // Concluído
            }

            sendBreakPacket(currentStage);

            if (colored) {
                byte[] colorData = {14, 11, 5, 4, 9}; // red, blue, lime, yellow, cyan
                int index = currentStage % colorData.length;

                sendBlockColorChange(blockId, colorData[index]);
            }

            currentStage++;
            lastUpdateTime = now;
        }
        return false;
    }

    private void sendBlockColorChange(int blockId, byte data) {
        try {
            PacketContainer packet = BukkitEngine.getManager().getProtocol().createPacket(PacketType.Play.Server.BLOCK_CHANGE);
            packet.getBlockPositionModifier().write(0, new BlockPosition(blockLocation.getBlockX(), blockLocation.getBlockY(), blockLocation.getBlockZ()));

            // Criar o WrappedBlockData a partir do id e data
            WrappedBlockData blockData = WrappedBlockData.fromHandle((blockId << 4) | (data & 0xF));
            packet.getBlockData().write(0, blockData);

            Bukkit.getOnlinePlayers().forEach(player -> {
                try {
                    BukkitEngine.getManager().getProtocol().sendServerPacket(player, packet);
                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "Não foi possível enviar o pacote de mudança de bloco...", e);
                }
            });
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "Erro ao criar pacote de mudança de bloco.", e);
        }
    }

    private void sendBreakPacket(int stage) {
        try {
            PacketContainer packet = BukkitEngine.getManager().getProtocol().createPacket(PacketType.Play.Server.BLOCK_BREAK_ANIMATION);
            packet.getIntegers().write(0, entityId); // ID único
            packet.getBlockPositionModifier().write(0, new BlockPosition(blockLocation.getBlockX(), blockLocation.getBlockY(), blockLocation.getBlockZ()));
            packet.getIntegers().write(1, stage); // Estágio de quebra

            Bukkit.getOnlinePlayers().forEach(player -> {
                try {
                    BukkitEngine.getManager().getProtocol().sendServerPacket(player, packet);
                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "Não foi possível enviar o pacote de quebra de bloco...", e);
                }
            });
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "Erro ao criar pacote de quebra de bloco.", e);
        }
    }
}