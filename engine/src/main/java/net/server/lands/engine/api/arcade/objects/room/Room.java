package net.server.lands.engine.api.arcade.objects.room;

import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.custom.RoomCustom;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.room.map.location.SignedLocation;
import net.server.lands.engine.api.arcade.objects.room.map.location.SyntheticLocation;
import net.server.lands.engine.api.arcade.objects.room.map.rollback.RollbackBlock;
import net.server.lands.engine.api.arcade.objects.room.map.rollback.pattern.Pattern;
import net.server.lands.engine.api.arcade.objects.room.team.Team;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPresetType;
import net.server.lands.engine.api.arcade.objects.room.world.WorldNameBuilder;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.StringUtil;
import net.server.lands.engine.util.list.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.github.paperspigot.Title;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Getter
@Setter
public abstract class Room {

    private final int id;
    private final String code;

    private final ArcadeHandler arcade;

    private final Map map;
    private final Slot slot;

    private RoomState state;
    private RoomType type;

    private final List<Team> teams = new ArrayList<>();

    private final List<Player> players = Collections.synchronizedList(new ArrayList<>());

    private final Set<UUID> reserves = Collections.synchronizedSet(new HashSet<>());
    private final Set<RollbackBlock> rollbackBlocks = Collections.synchronizedSet(new CopyOnWriteArraySet<>());

    private final java.util.Map<String, Object> properties = new HashMap<>();

    private RoomCustom custom;
    private Team winner;

    private int time, fullTime, minPlayers, maxPlayers;

    private boolean loaded = false, reserved = false;

    public Room(int id, ArcadeHandler arcade, Map map, Slot slot) {
        this.id = id;
        this.code = StringUtil.generateExclusiveCode(4);

        this.arcade = arcade;
        this.map = map;

        this.slot = slot;

        this.state = RoomState.WAITING;
        this.type = RoomType.CASUAL;

        this.maxPlayers = slot.getMaxPlayers();
    }

    public Room(int id, ArcadeHandler arcade, Map map, Slot slot, RoomType type) {
        this(id, arcade, map, slot);

        this.type = type;
    }

    @Override
    public boolean equals(Object arenaObj) {
        if (this == arenaObj) return true;
        if (arenaObj == null || getClass() != arenaObj.getClass()) return false;

        Room room = (Room) arenaObj;

        return arcade.getType().equals(room.getArcade().getType()) && id().equalsIgnoreCase(room.id()) && map.getId() == room.getMap().getId();
    }

    public String id() {
        return code + id;
    }

    public WorldNameBuilder getWorldNameBuilder() {
        return new WorldNameBuilder(arcade.getName(), map.getName(), id);
    }

    public World getWorld() {
        return Bukkit.getWorld(getWorldNameBuilder().build());
    }

    // Exclusive methods

    /**
     * Chamado quando um jogador entra na sala
     *
     * @param player Jogador
     */
    public void onEnter(Player player) {
    }

    /**
     * Chamado quando um jogador sai da sala
     *
     * @param player Jogador
     */
    public void onQuit(Player player) {
    }

    /**
     * Lidar com o tempo da partida
     */
    public void handleTimer() {

    }

    // Message
    public String getModeName() {
        return arcade.getType().getFullName();
    }

    public void send(String... message) {
        players.forEach(player -> player.sendMessage(message));
    }

    public void send(BaseComponent... message) {
        players.forEach(player -> player.sendMessage(message));
    }

    public void sound(Sound sound) {
        if (sound != null)
            players.forEach(player -> player.playSound(sound));
    }

    public void sound(Sound sound, float volume, float pitch) {
        if (sound != null)
            players.forEach(player -> player.playSound(sound, volume, pitch));
    }

    public void title(String title, String subTitle) {
        players.forEach(player -> player.sendTitle(new Title(title, subTitle, 0, 20, 60)));
    }

    public void title(String title) {
        title(title, "");
    }

    public boolean isFull() {
        return players.size() >= maxPlayers;
    }

    public boolean isCustom() {
        return type.equals(RoomType.CUSTOM);
    }

    public boolean isSlot(Slot slot) {
        return this.slot == slot;
    }

    public String getTimeFormat() {
        return TimeUtil.time(time);
    }

    public boolean isPlayer(UUID id) {
        return players.stream().anyMatch(player -> player.getUniqueId().equals(id));
    }

    /* Location Configuration */
    public void loadConfigurations() {

        // Buscando customização
        if (hasProperty("custom")) {
            UUID author = UUID.fromString((String) getProperty("author"));

            String mapListJson = (String) getProperty("mapList");

            List<Map> mapList = Arrays.asList(Engine.getGson().fromJson(mapListJson, Map[].class));

            int teamSize = (int) (hasProperty("team_size") ? getProperty("team_size") : slot.getMaxPlayers() / 2);

            this.custom = new RoomCustom(author, mapList, teamSize);

            /* Configurando jogadores mínimos e máximos */
            teams.forEach(team -> team.setMaxPlayers(teamSize));

            setMinPlayers(teamSize * teams.size());
            setMaxPlayers(teamSize * teams.size());
        }
    }

    /* Location */
    public boolean hasLocation(String key) {
        return map.hasLocation(key.toLowerCase());
    }

    public List<SignedLocation> getLocations() {
        return map.getLocations();
    }

    public List<SignedLocation> getLocationsByName(String key) {
        return map.getLocations().stream()
                .filter(location -> location.name().startsWith(key))
                .collect(Collectors.toList());
    }

    public List<SignedLocation> getSignedLocations(Predicate<SignedLocation> predicate) {
        return getLocations().stream().filter(predicate).collect(Collectors.toList());
    }

    public List<Location> getLocations(Predicate<SignedLocation> predicate) {
        return getLocations().stream()
                .filter(predicate)
                .map(location -> location.synthetic().of(getWorld()))
                .collect(Collectors.toList());
    }

    public List<Location> getLocations(String... keys) {
        List<Location> list = new ArrayList<>();

        for (String key : keys) {
            if (!hasLocation(key)) continue;

            Location location = map.getLocation(getWorld(), key.toLowerCase());

            list.add(location);
        }

        return list;
    }

    public Location getLocation(String key) {
        if (!map.hasLocation(key)) return null;

        SignedLocation signed = map.getLocation(key.toLowerCase());

        return signed.synthetic().of(getWorld());
    }

    public SyntheticLocation getSynthetic(String name) {
        if (!map.hasLocation(name)) return null;

        SignedLocation signed = map.getLocation(name.toLowerCase());

        return signed.synthetic();
    }

    // Team
    public Team buildTeam(TeamPresetType preset) {
        Location location = getLocation(preset.name().toLowerCase() + "_spawn");

        if (location == null)
            location = getLocation(preset.getName().toLowerCase() + "_spawn");

        return new TeamPreset(preset, this, location, slot.getMaxPlayers() / 2);
    }

    public List<Team> buildTeamList() {
        return Arrays.stream(TeamPresetType.values())
                .map(this::buildTeam)
                .collect(Collectors.toList());
    }

    public List<Team> buildTeamList(ChatColor... colors) {
        List<Team> teamList = buildTeamList();

        if (colors == null || colors.length == 0)
            return teamList;

        Set<ChatColor> colorSet = new HashSet<>(Arrays.asList(colors));

        return teamList.stream()
                .filter(team -> colorSet.contains(team.getColor()))
                .collect(Collectors.toList());
    }

    public List<Team> getLosers() {
        return teams.stream().filter(team -> hasWinner() && !team.equals(winner)).collect(Collectors.toList());
    }

    /* Rollback */
    public void addRollBack(Block block, Pattern pattern, RollbackBlock.RollbackType type) {
        rollbackBlocks.add(new RollbackBlock(block, pattern, type));
    }

    public void addRollBack(Block block, RollbackBlock.RollbackType type) {
        this.addRollBack(block, Pattern.of(block.getType(), block.getData()), type);
    }

    public RollbackBlock getRollback(Block block) {
        return rollbackBlocks.stream().filter(b -> block.equals(b.getBlock())).findFirst().orElse(null);
    }

    public boolean isReversible(Block block) {
        return getRollback(block) != null;
    }

    // Booleans methods
    public List<Profile> getProfiles() {
        return Engine.getProfileController().list(profile -> getPlayers().stream().anyMatch(player -> player.getUniqueId().equals(profile.getId())));
    }

    public boolean isAvailable() {
        return !isFull() && isPreGame() && isLoaded() && !isReserved();
    }

    public boolean isArcade(ArcadeType arcade) {
        return this.arcade.getType().equals(arcade);
    }

    public boolean isType(RoomType type) {
        return this.type == type;
    }

    public boolean isState(RoomState state) {
        return this.state == state;
    }

    public boolean isPreGame() {
        return isState(RoomState.WAITING) || isState(RoomState.STARTING);
    }

    public boolean hasWinner() {
        return winner != null;
    }

    public int getTotalPlayers() {
        return players.size();
    }

    public boolean isFullTeams() {
        return teams.stream().allMatch(Team::isFull);
    }

    public boolean isValidTeamDistribution() {
        if (teams.isEmpty()) return true;

        int full = (int) teams.stream().filter(Team::isFull).count(),
                notFull = (int) teams.stream().filter(team -> !team.isFull() && !team.getMembers().isEmpty()).count();

        return full != 1 || notFull < 1;
    }

    public void handleHealthBar() {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        Objective objective = scoreboard.registerNewObjective("healthBar", "health");

        objective.setDisplayName("§c❤");
        objective.setDisplaySlot(DisplaySlot.BELOW_NAME);

        getPlayers().forEach(player -> player.setScoreboard(scoreboard));
    }

    public boolean canBeCount() {
        return false;
    }

    /* Reserves */
    public boolean hasReserve(UUID id) {
        return reserves.contains(id);
    }

    public void addReserve(UUID id) {
        reserves.add(id);
    }

    public void removeReserve(UUID id) {
        reserves.remove(id);
    }

    /* Properties */
    public void writeProperty(String name, Object value) {
        properties.put(name.toLowerCase(), value);
    }

    public Object getProperty(String name) {
        return properties.get(name.toLowerCase());
    }

    public void removeProperty(String name) {
        properties.remove(name.toLowerCase());
    }

    public boolean hasProperty(String name) {
        return properties.containsKey(name.toLowerCase());
    }
}
