package br.minecraft.nord.pylon.bukkit.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.pylon.bukkit.event.EventHandler;
import br.minecraft.nord.pylon.profile.Profile;

@Getter
@AllArgsConstructor
public class ProfileEvent extends EventHandler {
    private final Profile profile;
}
