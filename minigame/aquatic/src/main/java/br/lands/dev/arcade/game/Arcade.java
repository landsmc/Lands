package br.lands.dev.arcade.game;

import br.lands.dev.arcade.menu.TeleportMenu;
import br.lands.dev.engine.bukkit.util.player.PlayerUtil;
import com.grinderwolf.swm.plugin.SWMPlugin;
import br.lands.dev.arcade.Aquatic;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.game.objects.ItemHandler;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.ArcadeHandler;
import br.lands.dev.engine.api.arcade.objects.death.DeathStyle;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.api.arcade.objects.room.team.Team;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPreset;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.api.arcade.slime.SlimeWorldApi;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.cooldown.Cooldown;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.bukkit.util.title.animation.TitleAnimation;
import br.lands.dev.engine.bukkit.menu.arcade.type.aquatic.AquaticMenu;
import br.lands.dev.engine.bukkit.service.manager.list.CooldownManager;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import br.lands.dev.engine.member.type.aquatic.AquaticMember;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import br.lands.dev.engine.util.list.bukkit.ColorUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.io.File;
import java.text.DecimalFormat;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@Setter
public class Arcade extends ArcadeHandler {
    private final File mapDirectory;
    private int arcadeMinPlayers;
    private int arcadeMaxPlayers;

    public Arcade(ArcadeType type, String mapSource, Integer minRooms, Integer maxRooms) {
        super(type, mapSource, minRooms, maxRooms);

        this.mapDirectory = new File(Aquatic.getInstance().getDataFolder().getAbsolutePath(), "/maps");
        this.arcadeMinPlayers = 4;
        this.arcadeMaxPlayers = 8;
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
            filteredArenas = filteredArenas.stream().filter(arena -> arena.getMap().getId() == route.getMapId()).toList();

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
                    .toList();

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
        return 2;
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
        if (sidebar == null) return;

        Arena arena = user.getArena();

        AquaticMember member = user.getMember();

        sidebar.clear();
        sidebar.addRow("date", "§8" + arena.id()
                + (arena.isType(RoomType.CUSTOM) ? " (C)" : ""));
        sidebar.blankRow();

        if (arena.isState(RoomState.PLAYING)) {
            sidebar.addRow("kills", "Kills: §a" + user.getKills());
            sidebar.blankRow();
            handleTeamStyle(arena, sidebar);

            if (!user.isPlayer()) {
                sidebar.blankRow();
                sidebar.addRow("state", user.isVanish() ? "§cMODO VANISH" : "§eMODO ESPECTADOR");
            }
        } else {
            sidebar.addRow("mode", "Modo: §a" + getType().getName());
            sidebar.addRow("map", "Mapa: §a" + arena.getMap().getName());
            sidebar.blankRow();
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
        TagHandler.updateTag(user.getAccount(), user.getTag());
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

                inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar ao Lobby").interact(event -> {
                    Account account = Engine.getAccountController().of(event.getPlayer().getUniqueId());

                    if (account != null)
                        account.redirectToLobby();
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

        if (!user.isState(PlayerState.RESPAWNING)) {
            inv.setItem(0, Item.of(Material.COMPASS, "§aTeleportador")
                    .interact(event -> new TeleportMenu(event.getPlayer()).build()));
            inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar ao lobby").interact(event -> {
                Account account = Engine.getAccountController().of(event.getPlayer().getUniqueId());

                if (account != null)
                    account.redirectToLobby();
            }));
        }
    }

    public void handleWaitingHotbar(PlayerInventory inv) {
        inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar ao lobby").interact(event -> {
            Account account = Engine.getAccountController().of(event.getPlayer().getUniqueId());
            if (account != null)
                account.redirectToLobby();
        }));
    }

    public void handleDeathHotbar(PlayerInventory inv) {
        inv.setItem(0, Item.of(Material.COMPASS, "§aTeleportador")
                .interact(event -> new TeleportMenu(event.getPlayer()).build()));

        inv.setItem(7, Item.of(Material.PAPER, "§aJogar novamente")
                .interact(event -> {
                    event.setCancelled(true);
                    event.getPlayer().performCommand("playagain");
                }));

        inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar ao lobby").interact(event -> {
            Account account = Engine.getAccountController().of(event.getPlayer().getUniqueId());
            if (account != null)
                account.redirectToLobby();
        }));
    }

    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        for (TeamPreset team : arena.getTeamsList()) {
            if (arena.isSlot(Slot.SOLO)) {
                User firstUser = arena.getFirstUser(team);
                if (firstUser == null || !firstUser.getState().equals(PlayerState.PLAYING) || firstUser.getLives() <= 0) continue;

                String prefix = firstUser.getColoredName() + ": ";
                String suffix = "§4§l" + Constant.HEART_SYMBOL + "§r" + (arena.isSlot(Slot.SOLO)
                        ? (firstUser.getLives() >= 3 ? "§a" : firstUser.getLives() == 2 ? "§e" : "§c") + firstUser.getLives()
                        : (arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() >= 3 ? "§a" : arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() == 2 ? "§e" : "§c") + arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum());
                sidebar.addRow(team.getName(), prefix + suffix);
            } else {
                if (team.isDead()) continue;

                String prefix = team.getBracketsName() + ": ";
                String suffix = "§4§l" + Constant.HEART_SYMBOL + "§r" + (arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() >= 3 ? "§a" : arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() == 2 ? "§e" : "§c") + arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum();
                sidebar.addRow(team.getName(), prefix + suffix);
            }
        }
    }

    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (TeamPreset team : arena.getTeamsList()) {
            if (arena.isSlot(Slot.SOLO)) {
                User firstUser = arena.getFirstUser(team);
                if (firstUser == null || !firstUser.getState().equals(PlayerState.PLAYING) || firstUser.getLives() <= 0) {
                    sidebar.removeRow(team.getName());
                    continue;
                }

                String prefix = firstUser.getColoredName() + ": ";
                String suffix = "§4§l" + Constant.HEART_SYMBOL + "§r" + (arena.isSlot(Slot.SOLO)
                        ? (firstUser.getLives() >= 3 ? "§a" : firstUser.getLives() == 2 ? "§e" : "§c") + firstUser.getLives()
                        : (arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() >= 3 ? "§a" : arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() == 2 ? "§e" : "§c") + arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum());
                sidebar.updateRow(team.getName(), prefix + suffix);
            } else {
                if (team.isDead()) {
                    sidebar.removeRow(team.getName());
                    continue;
                }

                String prefix = team.getBracketsName() + ": ";
                String suffix = "§4§l" + Constant.HEART_SYMBOL + "§r" + (arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() >= 3 ? "§a" : arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum() == 2 ? "§e" : "§c") + arena.getAliveUsers(team).stream().mapToInt(User::getLives).sum();
                sidebar.updateRow(team.getName(), prefix + suffix);
            }
        }
    }

    public void updateTeamStyleAll(Arena arena) {
        arena.getUsers().forEach(user -> updateTeamStyle(user.getArena(), user.getSidebar()));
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

            user.getAccount().send("§b+" + Util.formatNumber(xp) + " XP's");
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

        player.setHealth(player.getMaxHealth());

        if (!death.equals(DeathStyle.VOID) && !arcade.hasFlag(ArcadeFlag.NOT_PULL_BACK))
            arena.pullBack(player);

        // Definindo morte
        user.setLives(user.getLives() - 1);
        boolean died = user.died();
        user.setState(died ? PlayerState.DIED : PlayerState.RESPAWNING);
        Bukkit.getScheduler().runTaskLater(Aquatic.getInstance(), () -> updateTeamStyleAll(arena), 10L);

        // Enviar itens
        if (hasDamager) {
            ArcadeStats stats = damager.getMember().getStats(getType());
            Player damagerPlayer = damager.getPlayer();

            if (BukkitUtil.isInventoryFull(damagerPlayer)) return;

            Item random = ItemHandler.random(damager.getLastItem());

            damager.setLastItem(random);
            damager.setKills(damager.getKills() + 1);
            damager.getSidebar().updateRow("kills", "Kills: §a" + damager.getKills());
            stats.addInt(ArcadeNormalStat.KILLS, 1);
            damager.getMember().updateStats(stats);

            damagerPlayer.getInventory().addItem(random);
            damagerPlayer.sendMessage("§aUm item especial foi adicionado no seu inventário.");
            arena.send("§a" + damager.getColoredName() + "§7 recebeu o item §6§l" + (random.hasItemMeta() && random.getMeta().hasDisplayName() ? random.getMeta().getDisplayName() : random.getName()));
        }

        if (died) {
            PlayerUtil.removeLifeBar(player);
            arena.getPlayers().forEach(p -> p.playSound(player.getLocation(), Sound.AMBIENCE_THUNDER, 1f, 1f));
            if (hasDamager) {
                int gainXp = Engine.getRandom().ints(4, 6).findFirst().orElse(4);
                ArcadeStats stats = damager.getMember().getStats(getType());
                stats.addInt(ArcadeNormalStat.FINAL_KILLS, 1);
                damager.getMember().updateStats(stats);
                damager.addXp(gainXp);
                damager.getAccount().send("§b+" + gainXp + " XP's §7(Abate final)");
            }

            TitleAnimation.sendDefeatFrame(player, "", TimeUnit.SECONDS.toMillis(5));

            if (arena.getAliveTeams().size() == 1) {
                arena.getAliveTeams().stream()
                        .filter(winner -> !winner.equals(team))
                        .findFirst()
                        .ifPresent(arena::setWinner);

                arena.setState(RoomState.ENDING);
                return;
            }
        } else
            arena.send("§c" + player.getName() + " tem " + user.getLives() + " vida(s) restante(s)");

        arena.hideAndShow(player);
        updateTeamStyleAll(arena);
    }

    public void sendDiedMessage(Arena arena, User damager, User user, DeathStyle death) {
        if (death.equals(DeathStyle.NONE)) return;

        boolean hasDamager = damager != null;

        if (hasDamager)
            damager.getPlayer().playSound(Sound.SUCCESSFUL_HIT);

        String message = hasDamager
                ? death.getRandomDiedByMessage() + " " + damager.getColoredName() :
                death.getRandomUniqueMessage();

        arena.send(user.getColoredName() + " §7" + message + "§7.");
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
}
