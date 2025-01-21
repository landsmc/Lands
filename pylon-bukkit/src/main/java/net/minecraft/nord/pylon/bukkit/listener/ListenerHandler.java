package net.minecraft.nord.pylon.bukkit.listener;

import lombok.RequiredArgsConstructor;
import net.minecraft.nord.pylon.bukkit.BukkitPylon;
import net.minecraft.nord.pylon.util.Util;
import net.minecraft.nord.pylon.util.list.loader.ClassLoader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.logging.Level;

@RequiredArgsConstructor
public class ListenerHandler {

    private final BukkitPylon pylon;

    public void handle(String listenerDir) {
        Instant now = Instant.now();

        int success = 0;

        pylon.getLogger().info("[ListenerHandler] Registrando eventos...");

        for (Class<?> listenerClass : ClassLoader.getClassesForPackage(pylon, listenerDir)) {
            if (Listener.class.isAssignableFrom(listenerClass)) {
                try {
                    Listener listener = (Listener) listenerClass.newInstance();

                    pylon.getServer().getPluginManager().registerEvents(listener, pylon);

                    for (Method method : listenerClass.getMethods()) {
                        if (method.isAnnotationPresent(EventHandler.class))
                            success++;
                    }

                } catch (Exception e) {
                    pylon.getLogger().log(Level.WARNING, "Erro ao tentar registrar o evento " + listenerClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            pylon.getLogger().info("[ListenerHandler] Registro de eventos concluído. (Total de eventos registrados: " + success + " em " + Util.formatInstant(now) + ")");
        else
            pylon.getLogger().info("[ListenerHandler] Não há eventos para registrar.");
    }
}
