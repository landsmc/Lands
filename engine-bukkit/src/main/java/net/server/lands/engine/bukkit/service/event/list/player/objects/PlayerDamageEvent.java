package net.server.lands.engine.bukkit.service.event.list.player.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.bukkit.service.event.EventHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityDamageEvent;

@Getter
@Setter
@AllArgsConstructor
public class PlayerDamageEvent extends EventHandler implements Cancellable {

    private final Player player;
    private final EntityDamageEvent.DamageCause cause;

    private double damage, currentHealth;

    private final double finalDamage;

    private boolean cancelled;

    public boolean died() {
        return currentHealth <= 0.1;
    }

    public boolean isCause(EntityDamageEvent.DamageCause cause) {
        return this.cause.equals(cause);
    }

}
