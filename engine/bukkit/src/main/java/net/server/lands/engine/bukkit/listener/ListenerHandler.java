package net.server.lands.engine.bukkit.listener;

import net.server.lands.engine.event.IgnoreEvent;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.loader.ClassLoader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.logging.Level;

@RequiredArgsConstructor
public class ListenerHandler {

    private final BukkitEngine engine;

    public void handle(String listenerDir) {
        Instant now = Instant.now();

        int success = 0;

        engine.getLogger().info("[Listener] Registrando eventos...");

        for (Class<?> listenerClass : ClassLoader.getClassesForPackage(engine, listenerDir)) {
            if (listenerClass.isAnnotationPresent(IgnoreEvent.class)) continue;

            if (Listener.class.isAssignableFrom(listenerClass)) {
                try {
                    Listener listener = (Listener) listenerClass.getDeclaredConstructor().newInstance();

                    engine.getServer().getPluginManager().registerEvents(listener, engine);

                    for (Method method : listenerClass.getMethods()) {
                        if (method.isAnnotationPresent(EventHandler.class))
                            success++;
                    }

                } catch (Exception e) {
                    engine.getLogger().log(Level.WARNING, "Erro ao tentar registrar o evento " + listenerClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            engine.getLogger().info("[Listener] Registro de eventos concluído. (Total de eventos registrados: " + success + " em " + Util.formatInstant(now) + ")");
        else
            engine.getLogger().info("[Listener] Não há eventos para registrar.");
    }
}
