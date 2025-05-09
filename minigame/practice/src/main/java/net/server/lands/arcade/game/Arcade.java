package net.server.lands.arcade.game;

import com.grinderwolf.swm.plugin.SWMPlugin;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.arcade.Practice;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ArcadeStyle;
import net.server.lands.engine.api.arcade.objects.death.DeathStyle;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.UserProvider;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.room.team.Team;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.arcade.slime.SlimeWorldApi;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.level.LevelApi;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.cooldown.Cooldown;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.bukkit.menu.arcade.type.practice.PracticeMenu;
import net.server.lands.engine.bukkit.service.manager.list.CooldownManager;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.material.Bed;

import java.io.File;
import java.text.DecimalFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@Setter
@IgnoreEvent
public abstract class Arcade extends ArcadeHandler {

    private final File mapDirectory;

    private ArcadeStyle style;

    private final List<Material> blocksAllowedToBreak;

    public Arcade(ArcadeType type, String mapSource, Integer minRooms, Integer maxRooms) {
        super(type, mapSource, minRooms, maxRooms);

        this.mapDirectory = new File(Practice.getInstance().getDataFolder().getAbsolutePath(), "/maps");

        this.style = ArcadeStyle.NORMAL;
        this.blocksAllowedToBreak = new ArrayList<>();
    }

    @Override
    public boolean handle() {
        Engine.getLogger().info("Carregando " + getName() + "...");

        if (!loadMaps(mapDirectory)) {
            Engine.getLogger().warning("Não foi possível carregar os mapas de " + getName() + ".");
            return false;
        }

        List<Map> mapList = getMaps();

        if (mapList.isEmpty()) {
            Engine.getLogger().warning("Não há mapas no modo de jogo '" + getName() + "'...");
            return false;
        }

        int minRooms = getMinRooms();

        int mapIndex = 0;
        for (int index = 0; index < minRooms; index++) {
            Map map = mapList.get(mapIndex);

            if (map == null) continue;

            if (createArena(map, getType().getSlot(), RoomType.CASUAL) == null)
                return false;

            mapIndex = (mapIndex + 1) % mapList.size();
        }

        Engine.getLogger().info("Modo '" + getName() + "' iniciado com " + mapList.size() + " mapas.");

        return true;
    }

    @Override
    public void disable() {
        getArenas().clear();
    }

    @Override
    public Arena matchMaking(UUID sender, ArcadeRoute route) {
        Stream<Arena> arenas = getArenas()
                .stream()
                .filter(arena -> arena instanceof Arena && arena.getSlot().equals(route.getSlot()))
                .map(arena -> (Arena) arena);

        List<Arena> filteredArenas = arenas.collect(Collectors.toList());

        if (route.hasPreRequired() && !route.getArenaId().isEmpty())
            return filteredArenas.stream()
                    .filter(arena -> arena.isArcade(getType()) && arena.id().equalsIgnoreCase(route.getArenaId()) && arena.getMap().getId() == route.getMapId())
                    .findFirst()
                    .orElse(null);

        filteredArenas = filteredArenas.stream().filter(Room::isAvailable).collect(Collectors.toList());

        if (route.hasMap())
            filteredArenas = filteredArenas.stream().filter(arena -> arena.getMap().getId() == route.getMapId()).collect(Collectors.toList());

        return filteredArenas.stream()
                .max(Comparator.comparingInt(Arena::getTotalPlayers))
                .orElseGet(() -> CompletableFuture.supplyAsync(() -> createArena(route)).join());
    }

    @Override
    public Arena createArena(Map map, Slot slot, RoomType type) {
        int id = (getIdCounter().getAndIncrement() + 1);

        Engine.getLogger().info("[" + getName() + "/" + id + "] Gerando arena...");

        Arena arena = new Arena(id, this, map, slot);

        buildData(id, arena);

        return arena;
    }

    @Override
    public Arena createArena(ArcadeRoute route) {
        Map map = route.hasMap() ? getMap(route.getMapId()) : getRandomMap();

        if (map == null) {
            Engine.getLogger().severe("[Match Making] Erro ao gerar uma partida por requisição. Nenhum mapa foi encontrado!");
            return null;
        }

        int id = (getIdCounter().getAndIncrement() + 1);

        Arena arena = new Arena(id, this, map, getType().getSlot());

        Engine.getLogger().info("[Match Making - " + getName() + "/" + id + "] Gerando arena por requisição...");

        buildData(id, arena);

        return arena;
    }

    public Arena copyArena(Arena origin) {
        int id = origin.getId();

        Map map = origin.getMap();

        Engine.getLogger().info("[" + getName() + "/" + id + "] Copiando arena...");

        Arena arena = new Arena(id, origin.getArcade(), map, origin.getSlot());

        arena.setType(origin.getType());

        buildData(id, arena);

        return arena;
    }

    private void buildData(int id, Arena arena) {
        Instant start = Instant.now();

        Slot slot = arena.getSlot();

        Map map = arena.getMap();

        String[] split = map.getName().split(" ");

        String mapId = split.length > 1
                ? split[0] + "-" + split[1]
                : map.getName();

        String worldTemplate = getName().toLowerCase() + "-" + mapId.toLowerCase();

        String worldName = worldTemplate + "-" + id;

        SlimeWorldApi.cloneWorldFromTemplate(SWMPlugin.getInstance(), worldTemplate, worldName, () -> {

            final int maxPlayers = slot.getMaxPlayers();

            List<TeamPreset> teams = arena.buildTeamList(ChatColor.RED, ChatColor.BLUE)
                    .stream()
                    .map(team -> (TeamPreset) team)
                    .toList();

            int minPlayersByTeam = maxPlayers / 2;

            teams.forEach(team -> team.setMaxPlayers(minPlayersByTeam));

            arena.setMinPlayers(maxPlayers);
            arena.setMaxPlayers(maxPlayers);

            arena.getTeams().addAll(teams);

            this.handleEntities(arena);

            arena.setLoaded(true);

            getArenas().add(arena);

            Engine.getLogger().info("[" + getType().getName() + "/" + id + "] Arena gerada com sucesso. (Tempo: " + Util.formatInstant(start) + ")");
        });
    }

    // Métodos utilitários
    public int getRespawnTime() {
        return 5;
    }

    public boolean isStyle(ArcadeStyle style) {
        return this.style == style;
    }

    public boolean isAllowedToReceive(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (UserProvider.hasInstance(this) && !UserProvider.isInstance(this, user)) return false;

        return user != null && user.isState(PlayerState.PLAYING) && user.getArcade().getType() == getType()
                && user.getArena().isState(RoomState.PLAYING);
    }

    public boolean inArcade(Player player) {
        User user = (User) User.of(player.getUniqueId());

        return user != null && user.getArcade().getType() == getType();
    }

    public void handleEnter(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        handleSidebar(user);
        handleHotbar(player, user.getArena());
    }

    public void handleQuit(Player player) {

    }

    public void handleSidebar(User user) {
        Sidebar sidebar = user.getSidebar();

        Arena arena = user.getArena();

        PracticeMember member = user.getMember();

        sidebar.clear();
        sidebar.addRow("date", "§7" + DateUtil.getCurrentDate() + " §8" + arena.id()
                + (arena.isType(RoomType.CUSTOM) ? " (C)" : ""));
        sidebar.blankRow();

        addBaseboardSidebar(sidebar, 1);

        sidebar.addRow("mode", "Modo: §a" + arena.getModeName());
        sidebar.addRow("map", "Mapa: §a" + arena.getMap().getName());
        sidebar.blankRow();

        if (arena.isState(RoomState.PLAYING)) {
            handleTeamStyle(arena, sidebar);

            sidebar.blankRow();

            if (user.isPlayer()) {
                ArcadeStats stats = member.getStats(getType());

                sidebar.addRow("level", "Seu nível: " + LevelApi.getDefaultLevelColor(member.getInfoLevel()));
                sidebar.addRow("winstreak", "Winstreak: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)));
            } else {
                sidebar.addRow("state", user.isVanish() ? "§cMODO VANISH" : "§eMODO ESPECTADOR");
            }

        } else {
            if (user.isPlayer())
                arena.handleTimer(sidebar);
            else
                sidebar.addRow("state", user.isVanish() ? "§cMODO VANISH" : "§eMODO ESPECTADOR");

            ArcadeStats stats = member.getStats(getType());

            sidebar.blankRow();
            sidebar.addRow("players", "Players: §a" + arena.getUsers().size() + "/" + arena.getMaxPlayers());
            sidebar.addRow("winstreak", "Winstreak: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)));
        }

        sidebar.blankRow();
        sidebar.addWebsiteRow();
        addBaseboardSidebar(sidebar, 2);

        sidebar.display();
        TagHandler.updateTag(user.getProfile(), user.getTag());
    }

    public void addBaseboardSidebar(Sidebar sidebar, int index) {
        sidebar.addRow("baseboard_" + index, "§7§m--------------------");
    }

    public void handleEntities(Arena arena) {
    }

    public void handleHotbar(Player player, Arena arena) {
    }

    public void spawn(Player player, Arena arena) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Location spawn = user.hasTeam() && arena.isState(RoomState.PLAYING)
                ? user.getTeam().getSpawn()
                : arena.getLocation("spawn");

        player.teleport(spawn);
    }

    public void handleDefaultHotbar(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Arena arena = user.getArena();

        PlayerInventory inv = player.getInventory();

        player.clearInventory();

        boolean spectator = user.isSpectator() || user.isState(PlayerState.VANISH);

        if (user.isPlayer() && arena.isPreGame())
            handleWaitingHotbar(inv);

        if ((user.isState(PlayerState.DIED) || spectator) || arena.isState(RoomState.ENDING))
            handleDeathHotbar(inv);

        if (!user.isState(PlayerState.RESPAWNING))
            inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar").interact(event -> {
                Profile profile = Engine.getProfileController().of(event.getPlayer().getUniqueId());

                if (profile != null)
                    profile.redirectToLobby();
            }));
    }

    public void handleWaitingHotbar(PlayerInventory inv) {
        inv.setItem(4, Item.of(Material.EMERALD, "§aMenu do " + getType().getServer().getName())
                .interact(event -> new PracticeMenu(event.getPlayer()).build()));
    }

    public void handleDeathHotbar(PlayerInventory inv) {
        inv.setItem(0, Item.of(Material.SLIME_BALL, "§aJogar novamente")
                .interact(event -> event.getPlayer().performCommand("playagain")));
    }

    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        List<TeamPreset> teamList = arena.getTeamsList();

        switch (getStyle()) {
            case NORMAL: {
                teamList.forEach(team -> {
                    for (Player player : team.getPlayers()) {
                        if (!player.isOnline()) continue;

                        sidebar.addRow(team.getCodeId(), team.getColor() + player.getName() + ": §f" + Util.formatNumber(player.spigot().getPing()) + "ms");
                    }
                });
                break;
            }

            case BED: {
                teamList.forEach(team -> sidebar.addRow(team.getCodeId(), team.getBracketsName() + ": " + team.getBedName(arena.getAliveUsers(team).size())));
                break;
            }

        }
    }

    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        List<TeamPreset> teamList = arena.getTeamsList();

        switch (getStyle()) {
            case NORMAL: {
                teamList.forEach(team -> {
                    for (Player player : team.getPlayers()) {
                        if (!player.isOnline()) continue;

                        sidebar.updateRow(team.getCodeId(), team.getColor() + player.getName() + ": §f" + Util.formatNumber(player.spigot().getPing()) + "ms");
                    }
                });
                break;
            }

            case BED: {
                teamList.forEach(team -> sidebar.updateRow(team.getCodeId(), team.getBracketsName() + ": " + team.getBedName(arena.getAliveUsers(team).size())));
                break;
            }
        }
    }

    public void updateTeamStyleAll(Arena arena) {
        arena.getUsers().forEach(user -> updateTeamStyle(arena, user.getSidebar()));
    }

    public void handleStatistics(TeamPreset winner, List<TeamPreset> losers) {
        // Recolher os membros do time 'vencedor'
        for (UUID id : winner.getMembers()) {
            if (!User.has(id)) continue;

            User user = (User) User.of(id);

            PracticeMember member = user.getMember();

            int xp = Engine.getRandom().ints(4, 8).findFirst().orElse(4);

            member.addInfoLevelXp(xp);

            ArcadeStats stats = member.getStats(getType());

            stats.addInt(ArcadeNormalStat.WINS, 1);
            stats.addInt(ArcadeNormalStat.WIN_STREAK, 1);

            member.updateStats(stats);

            user.setXpGain(user.getXpGain() + xp);
            user.getProfile().send("§b+" + Util.formatNumber(xp) + " XP");
        }

        // Recolher os membros perdedores
        for (TeamPreset loser : losers) {
            if (loser.isDead()) continue;

            for (UUID id : loser.getMembers()) {
                if (!User.has(id)) continue;

                User user = (User) User.of(id);

                PracticeMember member = user.getMember();

                ArcadeStats stats = member.getStats(getType());

                stats.addInt(ArcadeNormalStat.DEFEATS, 1);
                stats.setInt(ArcadeNormalStat.WIN_STREAK, 0);

                member.updateStats(stats);
            }
        }
    }

    public void handleDied(User user, User damager, DeathStyle death) {
        Player player = user.getPlayer();

        Arena arena = user.getArena();

        TeamPreset team = user.getTeam();

        user.setCombat(null);

        if (damager != null) {
            damager.setCombat(null);

            damager.setKills(damager.getKills() + 1);
        }

        Arcade arcade = arena.getArcade();

        sendDiedMessage(arena, damager, user, death);

        // Partidas solos
        if (arena.isSlot(Slot.SOLO)) {
            if (isStyle(ArcadeStyle.POINT)) {
                handlePoint(arena, user, damager, death);
            } else if (isStyle(ArcadeStyle.BED)) {

                if (team.hasBed())
                    user.setState(PlayerState.RESPAWNING);
                else {
                    // Definindo vencedor
                    arena.getTeamsList().stream().filter(winner -> !winner.equals(team)).findFirst().ifPresent(arena::setWinner);

                    arena.setState(RoomState.ENDING);
                    user.setState(PlayerState.DIED);
                }

            } else {
                // Jogo padrão

                // Definindo vencedor
                arena.getTeamsList().stream().filter(winner -> !winner.equals(team)).findFirst().ifPresent(arena::setWinner);

                arena.setState(RoomState.ENDING);
                user.setState(PlayerState.DIED);
            }
        } else {
            // Partidas 2v2, 3v3, 4v4
            // É necessário verificar se o time todo está morto

            if (isStyle(ArcadeStyle.POINT)) {
            } else {
                // Jogo padrão


            }
        }

        arena.hideAndShow(player);

        BukkitEngine.getManager().getCooldown().resetCooldown(player);

        if (player.getHealth() < player.getMaxHealth())
            player.setHealth(player.getMaxHealth());

        if (!death.equals(DeathStyle.VOID) && !arcade.hasFlag(ArcadeFlag.NOT_PULL_BACK))
            arena.pullBack(player);
    }

    public void handlePoint(Arena arena, User user, User killer, DeathStyle death) {
    }

    public void sendDiedMessage(Arena arena, User damager, User user, DeathStyle death) {
        if (death.equals(DeathStyle.NONE)) return;

        boolean hasDamager = damager != null;

        if (hasDamager)
            damager.getPlayer().playSound(Sound.SUCCESSFUL_HIT);

        String message = hasDamager
                ? death.getRandomDiedByMessage() + " " + damager.getColoredName() :
                death.getRandomUniqueMessage();

        arena.send(user.getColoredName() + " §e" + message + "§e.");
    }

    public boolean isNearSpawn(Player player, Location location) {
        Arena arena = (Arena) getArena(player.getWorld());

        if (!hasFlag(ArcadeFlag.NON_BUILD_SPAWN)) return false;
        if (arena == null) return false;

        List<Location> spawnList = arena.getTeamsList()
                .stream()
                .map(Team::getSpawn)
                .toList();

        if (spawnList.stream()
                .anyMatch(spawn -> spawn.getWorld().getName().equalsIgnoreCase(location.getWorld().getName())
                        && spawn.distance(location) <= 3)) {
            player.sendMessage("§cVocê não pode colocar blocos perto do spawn.");
            return true;
        }

        return false;
    }

    public void setCooldown(Player player, String name, long time) {
        BukkitEngine.getManager().getCooldown().addCooldown(player.getUniqueId(), name, time);
    }

    public boolean hasCooldown(Player player, String name) {
        CooldownManager manager = BukkitEngine.getManager().getCooldown();

        if (manager.hasCooldown(player, name)) {

            Cooldown cooldown = manager.getCooldown(player, name);

            if (cooldown == null) return false;

            player.sendMessage("§cAguarde " + new DecimalFormat("#.#").format(cooldown.getRemaining()) + "s para usar '" + name + "' novamente.");
            return true;
        }

        return false;
    }

    public void handleBedBreak(Location location) {
        Block bedBlock =location.getBlock();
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
    }
}
