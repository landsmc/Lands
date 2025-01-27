package br.com.nord.engine.proxy.event;

import net.md_5.bungee.api.plugin.Event;
import br.com.nord.engine.proxy.ProxyEngine;

public class EventHandler extends Event {

    public void call() {
        ProxyEngine.getInstance().getProxy().getPluginManager().callEvent(this);
    }
}
