package br.lands.dev.engine.bukkit.util.bossbar.nms;

import br.lands.dev.engine.bukkit.util.reflection.ReflectionGeneral;
import net.minecraft.server.v1_8_R3.EntityTypes;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.Map;

public final class NMS {

    public static void sendPacket(Player player, Packet... packets) {

        if (player == null) {
            return;
        }

        PlayerConnection playerConnection = ((CraftPlayer) player).getHandle().playerConnection;

        if (playerConnection == null) {
            return;
        }

        for (Packet packet : packets) {
            if (packet != null) {

                try {

                    ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);

                } catch (Exception e) {

                    e.printStackTrace();
                }
            }
        }
    }

    public static void registerCustomEntity(String entityName, Class<?> entityClass, int entityId) {

        ReflectionGeneral.getField(EntityTypes.class, "c", Map.class).get(null).put(entityName, entityClass);
        ReflectionGeneral.getField(EntityTypes.class, "d", Map.class).get(null).put(entityClass, entityName);
        ReflectionGeneral.getField(EntityTypes.class, "e", Map.class).get(null).put(entityId, entityClass);
        ReflectionGeneral.getField(EntityTypes.class, "f", Map.class).get(null).put(entityClass, entityId);
        ReflectionGeneral.getField(EntityTypes.class, "g", Map.class).get(null).put(entityName, entityId);
    }
}
