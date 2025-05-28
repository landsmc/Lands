package br.lands.dev.engine.bukkit.api.bossbar.utils;

import java.lang.reflect.Field;

public class EntityUtils {

    public static synchronized int next() {
        try {
            Class<?> clazz = net.minecraft.server.v1_8_R3.Entity.class;
            Field field = clazz.getDeclaredField("entityCount");
            field.setAccessible(true);
            int id = field.getInt(null);
            field.set(null, id + 1);
            return id;
        } catch (Exception e) {
            return -1;
        }
    }
}