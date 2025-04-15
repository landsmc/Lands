package net.server.lands.arcade.game.objects.team;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPresetType;
import org.bukkit.Location;

@Getter
@Setter
public class Team extends TeamPreset {

    private long expiresAt = -1L;

    public Team(TeamPresetType type, Arena arena, Location base, int maxPlayers) {
        super(type, arena, base, maxPlayers);
    }

    public Arena getArena() {
        return (Arena) super.getArena();
    }

    @Override
    public boolean isDead() {
        return !hasBed() && super.isDead();
    }

    @Override
    public String getBedName(int aliveUsers) {
        return hasBed() ? (getExpiresAt() > -1L ? "§e" : "§a") + "✓" : aliveUsers > 0 ? "§a" + aliveUsers : "§c✘";
    }

    public boolean hasExpired() {
        return expiresAt > -1L && expiresAt <= System.currentTimeMillis();
    }

    public Location getGeneratorLocation() {
        return getArena().getLocation(String.format("generator_%s", getTypeName().toLowerCase()));
    }
}
