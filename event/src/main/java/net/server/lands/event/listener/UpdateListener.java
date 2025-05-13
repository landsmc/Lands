package net.server.lands.event.listener;

import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.event.Event;
import net.server.lands.event.game.Game;
import net.server.lands.event.user.User;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class UpdateListener implements Listener {

    @EventHandler
    public void onAsyncUpdate(AsyncUpdateEvent event) {

        if (event.isType(UpdateType.SECOND)) {

            Game game = Event.getGame();

            if (game != null)
                game.handlePulse();
        }
    }
}
