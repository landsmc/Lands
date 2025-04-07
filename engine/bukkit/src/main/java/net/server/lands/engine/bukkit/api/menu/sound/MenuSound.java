package net.server.lands.engine.bukkit.api.menu.sound;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Sound;

@Getter
@AllArgsConstructor
public enum MenuSound {

    DONE(Sound.NOTE_PIANO),
    ERROR(Sound.LAVA_POP),
    SUCCESS(Sound.NOTE_PLING),
    PAGINATED(Sound.WOOD_CLICK);

    private final Sound sound;
}