package net.server.lands.engine.bukkit.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.bukkit.event.EventHandler;
import net.server.lands.engine.profile.Profile;

@Getter
@AllArgsConstructor
public class ProfileEvent extends EventHandler {
    private final Profile profile;
}
