package net.minecraft.nord.pylon.arcade.room.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.minecraft.nord.pylon.arcade.room.Room;
import net.minecraft.nord.pylon.arcade.route.ArcadeRouteContext;
import net.minecraft.nord.pylon.profile.Profile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@RequiredArgsConstructor
public class ArenaSearchedEvent extends Event implements Cancellable {

    private final Profile sender;
    private final Room arena;

    private final ArcadeRouteContext route;

    @Setter
    private boolean cancelled = false;

    @Getter
    private static final HandlerList handlerList = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }
}
