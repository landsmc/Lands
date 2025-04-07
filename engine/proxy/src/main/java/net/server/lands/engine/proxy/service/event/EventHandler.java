package net.server.lands.engine.proxy.service.event;

import net.md_5.bungee.api.plugin.Event;
import net.server.lands.engine.proxy.ProxyEngine;

public class EventHandler extends Event {

    public void call() {
        ProxyEngine.getInstance().getProxy().getPluginManager().callEvent(this);
    }
}
