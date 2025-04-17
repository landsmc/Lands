package net.server.lands.arcade.game.objects.team;

import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.team.data.TeamData;
import net.server.lands.arcade.game.objects.team.data.structure.enums.Armor;
import net.server.lands.arcade.game.objects.team.data.structure.enums.Haste;
import net.server.lands.arcade.game.objects.team.data.structure.enums.Sword;
import net.server.lands.arcade.game.objects.team.data.structure.forge.Forge;
import net.server.lands.arcade.game.objects.team.data.structure.trap.Trap;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import net.server.lands.engine.api.arcade.objects.room.map.location.SyntheticLocation;
import net.server.lands.engine.api.arcade.objects.room.team.objects.IslandArea;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPresetType;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class Team extends TeamPreset {

    private TeamData data = new TeamData();

    private long expiresAt = -1L;

    public Team(TeamPresetType type, Arena arena, Location base, int maxPlayers) {
        super(type, arena, base, maxPlayers);

        data.setForge(new Forge(this));

        JsonObject island_data = arena.getMap().getConfig().getAsJsonObject("island_area");

        IslandArea area = new IslandArea(
                island_data.has("frontAndBack") ? island_data.get("frontAndBack").getAsInt() : 0,
                island_data.has("up") ? island_data.get("up").getAsInt() : 0,
                island_data.has("sides") ? island_data.get("sides").getAsInt() : 0
        );

        SyntheticLocation synthetic = arena.getSynthetic(type.name().toLowerCase() + "_spawn");

        area.setAxisX(synthetic != null && synthetic.isAxisX());

        data.setArea(area);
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

    public IslandArea getArea() {
        return data.getArea();
    }

    public boolean inIsland(Player player) {
        return inIsland(player.getLocation());
    }

    public boolean inIsland(Location location) {
        return Cuboid.isProtectedArea(getSpawn(), location, getArea().getFrontAndBack(), getArea().getUp(), getArea().getSides(), getArea().isAxisX());
    }

    public void destruct() {
        if (hasBed())
            getBedLocation().getBlock().setType(Material.AIR);

        setExpiresAt(-1L);
    }

    /* Trap System */
    public Queue<Trap> getTraps() {
        return data.getTraps();
    }

    public Map<UUID, Long> getInvaders() {
        return data.getInvaders();
    }

    public boolean isInvader(UUID id) {
        if (!getInvaders().containsKey(id)) return false;

        if (getInvaders().get(id) <= System.currentTimeMillis()) {
            getInvaders().remove(id);
            return false;
        }

        return true;
    }

    public void setInvader(Player player) {
        if (isInvader(player.getUniqueId())) return;

        getInvaders().put(player.getUniqueId(), System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(5));

        if (!getTraps().isEmpty()) {
            Trap trap = getTraps().poll();

            if (trap != null) {
                trap.execute(player, this);

                getPlayers().forEach(member -> member.sendMessage("§e" + player.getName() + "§c invadiu a sua ilha!"));
            }
        }
    }

    public int getTotalInvaders() {
        long currentTime = System.currentTimeMillis();

        getInvaders().entrySet().removeIf(entry -> entry.getValue() <= currentTime);

        return getInvaders().size();
    }

    /* Upgrade */
    public Sword getSword() {
        return data.getSword();
    }

    public Sword getNextSword() {
        return !hasSword() ? Sword.ONE : Sword.values()[getSword().ordinal() + 1];
    }

    public boolean isHighestSword() {
        return hasSword() && getSword().isHighest();
    }

    public boolean canBuySword(Player player) {
        if (isHighestSword()) return false;

        return BukkitUtil.getItemAmount(player, Material.DIAMOND) >= getNextSword().getAdjustedPrice((Arena) getArena());
    }

    public boolean hasSword() {
        return getSword() != null;
    }

    public Haste getHaste() {
        return data.getHaste();
    }

    public Haste getNextHaste() {
        return !hasHaste() ? Haste.ONE : Haste.values()[getHaste().ordinal() + 1];
    }

    public boolean isHighestHaste() {
        return hasHaste() && getHaste().isHighest();
    }

    public boolean canBuyHaste(Player player) {
        if (isHighestHaste()) return false;

        return BukkitUtil.getItemAmount(player, Material.DIAMOND) >= getNextHaste().getAdjustedPrice(getArena());
    }

    public boolean hasHaste() {
        return getHaste() != null;
    }

    public Armor getArmor() {
        return data.getArmor();
    }

    public Armor getNextArmor() {
        return !hasArmor() ? Armor.ONE : Armor.values()[getArmor().ordinal() + 1];
    }

    public boolean isHighestArmor() {
        return hasArmor() && getArmor().isHighest();
    }

    public boolean canBuyArmor(Player player) {
        if (isHighestArmor()) return false;

        return BukkitUtil.getItemAmount(player, Material.DIAMOND) >= getNextArmor().getAdjustedPrice(getArena());
    }

    public boolean hasArmor() {
        return getArmor() != null;
    }
}
