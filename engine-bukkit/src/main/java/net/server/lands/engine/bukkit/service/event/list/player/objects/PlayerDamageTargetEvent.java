package net.server.lands.engine.bukkit.service.event.list.player.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.bukkit.service.event.EventHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;

@Getter
@Setter
@AllArgsConstructor
public class PlayerDamageTargetEvent extends EventHandler implements Cancellable {

    private final Player damager, target;

    private final DamageCause cause;
    private final double finalDamage;

    private double damage, currentHealth;
    private boolean cancelled;

    public enum DamageCause {
        PROJECTILE, ENTITY
    }

    public boolean died() {
        return currentHealth <= 0.5;
    }
}
