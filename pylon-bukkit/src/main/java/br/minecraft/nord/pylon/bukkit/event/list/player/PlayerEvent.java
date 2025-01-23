package br.minecraft.nord.pylon.bukkit.event.list.player;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.pylon.bukkit.event.EventHandler;
import org.bukkit.entity.Player;

@Getter
@AllArgsConstructor
public class PlayerEvent extends EventHandler {
    private final Player player;
}
