package br.minecraft.nord.engine.proxy.listener;

import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.proxy.ProxyEngine;
import br.minecraft.nord.engine.util.Util;
import br.minecraft.nord.engine.util.list.loader.ClassLoader;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.logging.Level;

@RequiredArgsConstructor
public class ListenerHandler {

    private final ProxyEngine pylon;

    public void handle(String listenerDir) {
        Instant start = Instant.now();

        int success = 0;

        Engine.getLogger().info("[ListenerHandler] Registrando eventos...");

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
                    Engine.getLogger().log(Level.WARNING, "[ListenerHandler] Não foi possível registar o evento " + eventClass.getSimpleName(), e);
                }
            }
        }

        if (success > 0)
            Engine.getLogger().info("[ListenerHandler] Registro de eventos concluído. (Total: " + success + " em " + Util.formatInstant(start) + ")");
        else
            Engine.getLogger().warning("[ListenerHandler] Nenhum evento foi carregado.");
    }
}
