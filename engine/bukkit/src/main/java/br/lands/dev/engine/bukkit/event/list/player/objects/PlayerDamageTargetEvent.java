package br.lands.dev.engine.bukkit.event.list.player.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.bukkit.event.EventHandler;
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
        return finalDamage >= (currentHealth + 0.5);
    }
}
