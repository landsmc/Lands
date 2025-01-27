package br.com.nord.engine.bukkit.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.com.nord.engine.bukkit.event.EventHandler;
import br.com.nord.engine.profile.Profile;

@Getter
@AllArgsConstructor
public class ProfileEvent extends EventHandler {
    private final Profile profile;
}
