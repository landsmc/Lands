package br.minecraft.nord.engine.bukkit.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.engine.bukkit.event.EventHandler;
import br.minecraft.nord.engine.profile.Profile;

@Getter
@AllArgsConstructor
public class ProfileEvent extends EventHandler {
    private final Profile profile;
}
