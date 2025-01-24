package br.minecraft.nord.engine.proxy.event;

import net.md_5.bungee.api.plugin.Event;
import br.minecraft.nord.engine.proxy.ProxyEngine;

public class EventHandler extends Event {

    public void call() {
        ProxyEngine.getInstance().getProxy().getPluginManager().callEvent(this);
    }
}
