package net.minecraft.nord.pylon.proxy.listener;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.proxy.ProxyPylon;
import net.minecraft.nord.pylon.util.Util;
import net.minecraft.nord.pylon.util.list.loader.ClassLoader;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.logging.Level;

@RequiredArgsConstructor
public class ListenerHandler {

    private final ProxyPylon pylon;

    public void handle(String listenerDir) {
        Instant start = Instant.now();

        int success = 0;

        Pylon.getLogger().info("[ListenerHandler] Registrando eventos...");

        for (Class<?> eventClass : ClassLoader.getClassesForPackage(pylon, listenerDir)) {
            if (Listener.class.isAssignableFrom(eventClass)) {
                try {
                    Listener listener = (Listener) eventClass.newInstance();

                    pylon.getProxy().getPluginManager().registerListener(pylon, listener);

                    for (Method method : eventClass.getDeclaredMethods()) {
                        if (method.isAnnotationPresent(EventHandler.class))
                            success++;
                    }

                } catch (Exception e) {
                    Pylon.getLogger().log(Level.WARNING, "[ListenerHandler] Não foi possível registar o evento " + eventClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            Pylon.getLogger().info("[ListenerHandler] Registro de eventos concluído. (Total: " + success + " em " + Util.formatInstant(start) + ")");
        else
            Pylon.getLogger().warning("[ListenerHandler] Nenhum evento foi carregado.");
    }
}
