package br.lands.dev.arcade.structure.team;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.StringUtil;
import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.arcade.structure.team.objects.forge.Forge;
import br.lands.dev.arcade.structure.team.objects.upgrade.TeamUpgrade;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.armor.ArmorProtection;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.haste.Haste;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.sword.Sword;
import br.lands.dev.arcade.structure.team.objects.upgrade.structure.trap.Trap;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.api.arcade.objects.room.map.location.SyntheticLocation;
import br.lands.dev.engine.api.arcade.objects.room.team.objects.IslandArea;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPreset;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPresetType;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.material.Bed;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Getter
@Setter
@ToString
public class Team extends TeamPreset {

    private final Forge forge;
    private final IslandArea area;

    private final Map<UUID, Long> invaders;

    private TeamUpgrade upgrade;

    private Location chest, enderChest;

    private String chestHologramId, enderHologramId;

    private long bedExpiresAt = -1L;

    public Team(TeamPresetType type, Arena arena, Location base, int maxPlayers) {
        super(type, arena, base, maxPlayers);

        this.forge = new Forge(arena, this);

        this.invaders = new ConcurrentHashMap<>();
        this.upgrade = new TeamUpgrade();

        JsonObject json = arena.getMap().getConfig().get("island_area").getAsJsonObject();

        IslandArea area = new IslandArea(
                json.has("frontAndBack") ? json.get("frontAndBack").getAsInt() : 0,
                json.has("up") ? json.get("up").getAsInt() : 0,
                json.has("sides") ? json.get("sides").getAsInt() : 0
        );

        SyntheticLocation synthetic = arena.getSynthetic(type.name().toLowerCase() + "_spawn");

        area.setAxisX(synthetic != null && synthetic.isAxisX());

        this.area = area;
    }

    @Override
    public boolean isDead() {
        return !hasBed() && getAliveUsers().isEmpty();
    }

    @Override
    public String getBedName(int aliveUsers) {
        return hasBed() ? (bedExpiresAt > -1L ? "§e" : "§a") + "✓" : aliveUsers > 0 ? "§a" + aliveUsers : "§c✘";
    }

    public void handleChests() {

        Location base = getSpawn();

        if (!base.getChunk().isLoaded())
            base.getChunk().load();

        for (Block block : Cuboid.getBlocksFromCenterWithFixedY(base, area.getFrontAndBack() + 5, block -> block.getType().name().contains("CHEST"))) {

            if (chest == null && block.getType() == Material.CHEST) {
                chest = block.getLocation();
            } else if (enderChest == null && block.getType() == Material.ENDER_CHEST) {
                enderChest = block.getLocation();
            }

            if (chest != null && enderChest != null) break;
        }

        if (chest != null) {
            chest = chest.clone().add(0.5, -1, 0.5);

            chest.getChunk().load();

            chestHologramId = StringUtil.generateExclusiveCode(24);

            handleChestHologram(chestHologramId, chest);
        }

        if (enderChest != null) {
            enderChest = enderChest.clone().add(0.5, -1, 0.5);

            enderChest.getChunk().load();

            enderHologramId = StringUtil.generateExclusiveCode(24);

            handleChestHologram(enderHologramId, enderChest);
        }
    }

    private void handleChestHologram(String id, Location location) {
        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(id, location);

        hologram.setText(List.of(
                "§eBata no baú",
                "§epara depositar."
        ));
    }

    public void removeChestsHologram() {
        if (enderHologramId != null)
            BukkitEngine.getManager().getHologram().removeServer(enderHologramId);

        if (chestHologramId != null)
            BukkitEngine.getManager().getHologram().removeServer(chestHologramId);
    }

    public ForgeGenerator getForge(BedOre ore) {
        return forge.getGenerators().values()
                .stream()
                .filter(generator -> generator.getOre().equals(ore))
                .findFirst()
                .orElse(null);
    }

    public ForgeGenerator getForge(String id) {
        return forge.getGenerators().get(id);
    }

    public List<User> getAliveUsers() {
        return ((Arena) getArena()).getAliveUsers(this);
    }

    public boolean inIsland(Player player) {
        return inIsland(player.getLocation());
    }

    public boolean inIsland(Location location) {
        return Cuboid.isProtectedArea(getSpawn(), location, area.getFrontAndBack(), area.getUp(), area.getSides(), area.isAxisX());
    }

    public boolean hasExpired() {
        long currentTime = System.currentTimeMillis();
        return bedExpiresAt > -1L && bedExpiresAt <= currentTime;
    }

    public void destructBed() {
        if (!hasBed()) return;

        Block bedBlock = getBedLocation().getBlock();
        Material type = bedBlock.getType();

        if (type != Material.BED_BLOCK) return;

        Bed bed = (Bed) bedBlock.getState().getData();

        BlockFace facing = bed.getFacing();
        boolean isHead = bed.isHeadOfBed();

        Block otherPart = isHead
                ? bedBlock.getRelative(facing.getOppositeFace())
                : bedBlock.getRelative(facing);

        // Remove as duas partes
        bedBlock.setType(Material.AIR);
        otherPart.setType(Material.AIR);

        setBedExpiresAt(-1L);
    }

    /* Trap System */
    public Queue<Trap> getTraps() {
        return upgrade.getTraps();
    }

    public boolean isInvader(UUID id) {
        if (!invaders.containsKey(id)) return false;

        if (invaders.get(id) <= System.currentTimeMillis()) {
            invaders.remove(id);
            return false;
        }

        return true;
    }

    public void setInvader(Player player) {
        if (isInvader(player.getUniqueId())) return;

        invaders.put(player.getUniqueId(), System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(5));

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

        invaders.entrySet().removeIf(entry -> entry.getValue() <= currentTime);

        return invaders.size();
    }

    /* Upgrade */
    public Sword getSword() {
        return upgrade.getSword();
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
        return upgrade.getHaste();
    }

    public Haste getNextHaste() {
        return !hasHaste() ? Haste.ONE : Haste.values()[getHaste().ordinal() + 1];
    }

    public boolean isHighestHaste() {
        return hasHaste() && getHaste().isHighest();
    }

    public boolean canBuyHaste(Player player) {
        if (isHighestHaste()) return false;

        return BukkitUtil.getItemAmount(player, Material.DIAMOND) >= getNextHaste().getAdjustedPrice((Arena) getArena());
    }

    public boolean hasHaste() {
        return getHaste() != null;
    }

    public ArmorProtection getArmor() {
        return upgrade.getArmor();
    }

    public ArmorProtection getNextArmor() {
        return !hasArmor() ? ArmorProtection.ONE : ArmorProtection.values()[getArmor().ordinal() + 1];
    }

    public boolean isHighestArmor() {
        return hasArmor() && getArmor().isHighest();
    }

    public boolean canBuyArmor(Player player) {
        if (isHighestArmor()) return false;

        return BukkitUtil.getItemAmount(player, Material.DIAMOND) >= getNextArmor().getAdjustedPrice((Arena) getArena());
    }

    public boolean hasArmor() {
        return getArmor() != null;
    }
}
