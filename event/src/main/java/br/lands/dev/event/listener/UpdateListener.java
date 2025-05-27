package br.lands.dev.event.listener;

import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;
import br.lands.dev.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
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
