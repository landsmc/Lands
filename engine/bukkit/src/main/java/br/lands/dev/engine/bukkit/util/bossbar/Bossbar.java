package br.lands.dev.engine.bukkit.util.bossbar;

import br.lands.dev.engine.bukkit.util.bossbar.constructor.BossbarConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

@Getter
@Setter
public abstract class Bossbar implements BossbarConstructor {

    protected static final float MAX_HEALTH = 300;

    protected static final int MAX_DURATION = Integer.MAX_VALUE;

    protected boolean spawned;

    protected Location location;

    protected String message;

    protected float health;

    protected int duration;

    public Bossbar(String message, Location location) {
        this.location = location;
        this.message = message;
        this.duration = MAX_DURATION;
        this.health = MAX_HEALTH;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public Bossbar setMessage(String message) {
        this.message = message;

        return this;
    }

    @Override
    public float getPercentage() {
        return health / MAX_HEALTH;
    }

    @Override
    public Bossbar setPercentage(float percentage) {
        percentage = clamp(percentage, 0F, 1F);

        health = percentage * MAX_HEALTH;

        return this;
    }

    public void increaseDuration() {
        duration++;
    }

    public void decreaseDuration() {
        duration--;
    }

    public boolean isExpired() {
        return duration <= 0;
    }

    protected <T extends Comparable<T>> T clamp(T value, T min, T max) {
        if (value.compareTo(min) < 0) {
            return min;
        } else if (value.compareTo(max) > 0) {
            return max;
        } else {
            return value;
        }
    }
}
