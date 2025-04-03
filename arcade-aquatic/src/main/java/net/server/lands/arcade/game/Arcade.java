package net.server.lands.arcade.game;

import com.grinderwolf.swm.plugin.SWMPlugin;
import net.server.lands.arcade.Aquatic;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ItemHandler;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.death.DeathStyle;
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
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.cooldown.Cooldown;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.api.title.TitleAnimation;
import net.server.lands.engine.bukkit.service.menu.arcade.type.aquatic.AquaticMenu;
import net.server.lands.engine.bukkit.service.manager.list.CooldownManager;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.aquatic.AquaticMember;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.PlayerInventory;

import java.io.File;
import java.text.DecimalFormat;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Arcade extends ArcadeHandler {

    private final File mapDirectory;

    public Arcade(ArcadeType type, String mapSource, Integer minRooms, Integer maxRooms) {
        super(type, mapSource, minRooms, maxRooms);

        this.mapDirectory = new File(Aquatic.getInstance().getDataFolder().getAbsolutePath(), "/maps");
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

            if (createArena(map, getType().getSlot(), RoomType.TRAIN) == null)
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

        return filteredArenas.stream().findFirst().orElseGet(() -> CompletableFuture.supplyAsync(() -> createArena(route)).join());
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

            List<TeamPreset> teams = arena.buildTeamList()
                    .stream()
                    .map(team -> (TeamPreset) team)
                    .collect(Collectors.toList());

            int minPlayersByTeam = maxPlayers / 2;

            teams.forEach(team -> team.setMaxPlayers(minPlayersByTeam));

            arena.setMinPlayers(getMinPlayers());
            arena.setMaxPlayers(getMaxPlayers());

            arena.getTeams().addAll(teams);

            this.handleEntities(arena);

            arena.setLoaded(true);

            getArenas().add(arena);

            Engine.getLogger().info("[" + getType().getName() + "/" + id + "] Arena gerada com sucesso. (Tempo: " + Util.formatInstant(start) + ")");
        });
    }

    // Métodos utilitários
    public int getRespawnTime() {
        return 3;
    }

    public int getMinPlayers() {
        return 6;
    }

    public int getMaxPlayers() {
        return 8;
    }

    public boolean isAllowedToReceive(Player player) {
        User user = (User) User.of(player.getUniqueId());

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

        AquaticMember member = user.getMember();

        sidebar.clear();
        sidebar.addRow("date", "§7" + DateUtil.getCurrentDate() + " §8" + arena.id()
                + (arena.isType(RoomType.CUSTOM) ? " (C)" : ""));
        sidebar.blankRow();

        sidebar.addRow("mode", "Modo: §a" + getType().getName());
        sidebar.addRow("map", "Mapa: §a" + arena.getMap().getName());
        sidebar.blankRow();

        if (arena.isState(RoomState.PLAYING)) {
            handleTeamStyle(arena, sidebar);

            if (!user.isPlayer()) {
                sidebar.blankRow();
                sidebar.addRow("state", user.isVanish() ? "§cMODO VANISH" : "§eMODO ESPECTADOR");
            }
        } else {
            if (user.isPlayer()) {
                arena.handleTimer(sidebar);

                sidebar.blankRow();

                ArcadeStats stats = member.getStats(getType());

                sidebar.addRow("level", "Seu nível: " + member.getLevelId());
                sidebar.addRow("winstreak", "Winstreak: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)));
            } else
                sidebar.addRow("state", user.isVanish() ? "§cMODO VANISH" : "§eMODO ESPECTADOR");

            sidebar.blankRow();
            sidebar.addRow("players", "Players: §a" + arena.getUsers().size() + "/" + arena.getMaxPlayers());
        }

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getProfile(), user.getTag());
    }

    public void handleEntities(Arena arena) {
    }

    public void handleHotbar(Player player, Arena arena) {
        User user = (User) User.of(player.getUniqueId());

        PlayerInventory inv = player.getInventory();

        if (arena.isState(RoomState.PLAYING)) {
            player.clearInventory();

            if (user.isState(PlayerState.PLAYING)) {
                Team team = user.getTeam();

                BukkitUtil.sendLeatherArmor(player, team.getRgb());

                inv.setItem(0, Item.of(Material.WOOD_SWORD)
                        .flags(ItemFlag.values())
                        .unbreakable());

                inv.setItem(1, Item.of(Material.WOOL, ColorUtil.getIdByColor(team.getColor())).amount(16));

            } else if (user.isState(PlayerState.DIED)) {
                handleDeathHotbar(player.getInventory());
            }

        } else {
            if (user.isPlayer() && arena.isPreGame()) {
                player.clearInventory();

                inv.setItem(4, Item.of(Material.EMERALD, "§aMenu do " + ServerType.AQUATIC.getName())
                        .interact(event -> new AquaticMenu(event.getPlayer()).build()));

                inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar").interact(event -> {
                    Profile profile = Engine.getProfileController().of(event.getPlayer().getUniqueId());

                    if (profile != null)
                        profile.redirectToLobby();
                }));
            }

            if (arena.isState(RoomState.ENDING))
                handleDeathHotbar(player.getInventory());
        }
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
                .interact(event -> new AquaticMenu(event.getPlayer()).build()));
    }

    public void handleDeathHotbar(PlayerInventory inv) {
        inv.setItem(0, Item.of(Material.FIREWORK, "§aJogar novamente")
                .interact(event -> {
                    event.setCancelled(true);
                    event.getPlayer().performCommand("playagain");
                }));
    }

    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        List<TeamPreset> teamList = arena.getTeamsList();

        for (TeamPreset team : teamList) {
            if (team.isDead()) continue;

            User firstUser = arena.getFirstUser(team);

            String prefix = (arena.isSlot(Slot.SOLO) && firstUser != null
                    ? firstUser.getColoredName()
                    : team.getBracketsName())
                    + ": ";

            String suffix = (arena.isSlot(Slot.SOLO) && firstUser != null
                    ? "§7" + firstUser.getLives()
                    : "§7" + arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum())
                    + "§c" + Constant.HEART_SYMBOL;

            sidebar.addRow(team.getCodeId(), prefix + suffix);
        }
    }

    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        List<TeamPreset> teamList = arena.getTeamsList();

        for (TeamPreset team : teamList) {
            if (team.isDead()) continue;

            User firstUser = arena.getFirstUser(team);

            String prefix = (arena.isSlot(Slot.SOLO) && firstUser != null
                    ? firstUser.getColoredName()
                    : team.getBracketsName())
                    + ": ";

            String suffix = (arena.isSlot(Slot.SOLO) && firstUser != null
                    ? "§7" + firstUser.getLives()
                    : "§7" + arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum())
                    + "§c" + Constant.HEART_SYMBOL;

            sidebar.updateRow(team.getCodeId(), prefix + suffix);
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

            AquaticMember member = user.getMember();

            int xp = Engine.getRandom().ints(7, 12).findFirst().orElse(7);

            ArcadeStats stats = member.getStats(getType());

            stats.addInt(ArcadeNormalStat.WINS, 1);
            stats.addInt(ArcadeNormalStat.WIN_STREAK, 1);

            member.updateStats(stats);

            user.addXp(xp);

            user.getProfile().send("§b+" + Util.formatNumber(xp) + " XP's");
        }

        // Recolher os membros perdedores
        for (TeamPreset loser : losers) {
            if (loser.isDead()) continue;

            for (UUID id : loser.getMembers()) {
                if (!User.has(id)) continue;

                User user = (User) User.of(id);

                AquaticMember member = user.getMember();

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

        boolean hasDamager = damager != null;

        user.setCombat(null);

        if (hasDamager) {
            damager.setCombat(null);

            damager.setKills(damager.getKills() + 1);
        }

        Arcade arcade = arena.getArcade();

        sendDiedMessage(arena, damager, user, death);

        BukkitEngine.getManager().getCooldown().resetCooldown(player);

        if (player.getHealth() < player.getMaxHealth())
            player.setHealth(player.getMaxHealth());

        if (!death.equals(DeathStyle.VOID) && !arcade.hasFlag(ArcadeFlag.NOT_PULL_BACK))
            arena.pullBack(player);

        // Definindo morte

        boolean died = user.died();

        user.setState(died ? PlayerState.DIED : PlayerState.RESPAWNING);

        user.setLives(user.getLives() - 1);

        // Enviar itens
        if (hasDamager) {
            Player damagerPlayer = damager.getPlayer();

            if (BukkitUtil.isInventoryFull(damagerPlayer)) return;

            Item random = ItemHandler.random(damager.getLastItem());

            damager.setLastItem(random);

            damagerPlayer.getInventory().addItem(random);

            damagerPlayer.sendMessage("§aUm item especial foi adicionado no seu inventário.");
        }

        if (died) {
            // Abate final
            if (hasDamager) {
                int gainXp = Engine.getRandom().ints(4, 6).findFirst().orElse(4);

                damager.addXp(gainXp);

                damager.getProfile().send("§b+" + gainXp + " XP's §7(Abate final)");
            }

            TitleAnimation.sendDefeatFrame(player, "", TimeUnit.SECONDS.toMillis(5));

            // Só existe um time vivo, ele vai ser o vencedor
            if (arena.getAliveTeams().size() == 1) {
                arena.getAliveTeams().stream()
                        .filter(winner -> !winner.equals(team))
                        .findFirst()
                        .ifPresent(arena::setWinner);

                arena.setState(RoomState.ENDING);
                return;
            }

            user.setTag(Tag.SPECTATOR.getBuilder());
        }

        arena.hideAndShow(user);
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
                .collect(Collectors.toList());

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
}
