package net.server.lands.engine.proxy.listener.list.server;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.service.event.list.update.UpdateEvent;

import java.util.concurrent.CompletableFuture;

public class UpdateListener implements Listener {

    @EventHandler
    public void onUpdate(UpdateEvent event) {
        CompletableFuture.runAsync(() -> {
            Engine.getServerData().updatePlayerList(ProxyServer.getInstance().getOnlineCount());

            Engine.getPartyData().checkReconnections();

            Engine.getProfileController().list().forEach(Profile::check);
        });
    }
}
