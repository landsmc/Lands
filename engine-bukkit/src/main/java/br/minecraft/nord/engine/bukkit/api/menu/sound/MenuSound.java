package br.minecraft.nord.engine.bukkit.api.menu.sound;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Sound;

@Getter
@AllArgsConstructor
public enum MenuSound {

    DONE(Sound.ITEM_PICKUP),
    ERROR(Sound.ITEM_BREAK),
    SUCCESS(Sound.ORB_PICKUP),
    PAGINATED(Sound.CLICK);

    private final Sound sound;
}