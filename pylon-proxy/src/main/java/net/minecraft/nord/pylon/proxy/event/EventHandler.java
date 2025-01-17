package net.minecraft.nord.pylon.proxy.event;

import net.md_5.bungee.api.plugin.Event;
import net.minecraft.nord.pylon.proxy.ProxyPylon;

public class EventHandler extends Event {

    public void call() {
        ProxyPylon.getInstance().getProxy().getPluginManager().callEvent(this);
    }
}
