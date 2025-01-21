package net.minecraft.nord.pylon.bukkit.event.list.player.objects;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.bukkit.api.cooldown.Cooldown;
import net.minecraft.nord.pylon.bukkit.event.list.player.PlayerEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;

@Getter
@Setter
public class PlayerCooldownStartEvent extends PlayerEvent implements Cancellable {

    private final Cooldown cooldown;

    private boolean cancelled = false;

    public PlayerCooldownStartEvent(Player player, Cooldown cooldown) {
        super(player);

        this.cooldown = cooldown;
    }
}
