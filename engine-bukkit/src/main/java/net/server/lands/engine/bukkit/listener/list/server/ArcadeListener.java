package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.bukkit.event.list.arcade.ArcadeArenaEnterEvent;
import net.server.lands.engine.profile.Profile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.List;
import java.util.UUID;

public class ArcadeListener implements Listener {

    @EventHandler
    public void onArenaEnter(ArcadeArenaEnterEvent event) {
        Room arena = event.getArena();

        ArcadeRoute route = event.getRoute();

        if (route.getCompanions().isEmpty()) return;
        if (!route.isState(PlayerState.PLAYING)) return;

        if (arena.isFull()) return;

        // Caso a rota tenha companheiros, enviar eles para a arena
        Slot slot = route.getSlot();

        // Pegar somente o necessário
        List<UUID> companions = route.getCompanions().subList(0, slot.getMaxPlayers() - 1);

        for (UUID id : companions) {
            Profile profile = Engine.getProfileData().of(id);

            if (profile == null || !profile.isOnline()) {
                continue;
            }

            profile.redirectTo(arena, PlayerState.PLAYING);
        }

    }
}
