package net.minecraft.nord.pylon.bukkit.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.nord.pylon.bukkit.event.EventHandler;
import net.minecraft.nord.pylon.profile.Profile;

@Getter
@AllArgsConstructor
public class ProfileEvent extends EventHandler {
    private final Profile profile;
}
