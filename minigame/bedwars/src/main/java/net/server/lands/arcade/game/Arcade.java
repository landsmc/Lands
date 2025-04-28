package net.server.lands.arcade.game;

import com.grinderwolf.swm.plugin.SWMPlugin;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.arcade.BedWars;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.arena.context.objects.event.Event;
import net.server.lands.arcade.game.arena.context.objects.event.phase.EventPhase;
import net.server.lands.arcade.game.arena.context.objects.top.enums.TopType;
import net.server.lands.arcade.menu.custom.team.TeamSelectorMenu;
import net.server.lands.arcade.menu.game.play.PlayAgainMenu;
import net.server.lands.arcade.menu.game.teleport.TeleportMenu;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.context.UserContext;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.custom.RoomCustom;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.slime.SlimeWorldApi;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.server.HologramServer;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.menu.arcade.type.bedwars.BedWarsMenu;
import net.server.lands.engine.bukkit.service.manager.Manager;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.bukkit.util.title.TitleAnimation;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.BedWarsItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.stats.BedStats;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.TimeUtil;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.io.File;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.server.lands.engine.util.list.bukkit.BukkitUtil.getItemAmount;

public abstract class Arcade extends ArcadeHandler {

    private final File mapsDirectory;

    @Getter
    private final Manager manager;

    public Arcade(ArcadeType type, String mapSource, Integer minRooms, Integer maxRooms) {
        super(type, mapSource, minRooms, maxRooms);

        this.mapsDirectory = new File(BedWars.getInstance().getDataFolder().getAbsolutePath(), "/maps");

        this.manager = BukkitEngine.getManager();
    }

    @Override
    public boolean handle() {
        Engine.getLogger().info("[" + getName() + "] Iniciando jogo...");

        if (!loadMaps(mapsDirectory)) return false;

        List<Map> availableMaps = getMaps();

        if (availableMaps.isEmpty()) {
            Engine.getLogger().warning("[" + getName() + "] Não há mapas disponíveis para este jogo.");
            return false;
        }

        int numRooms = getMinRooms(),
                casualRooms = (int) Math.floor(numRooms * 0.7), // 70% das salas serão casual,
                rankedRooms = numRooms - casualRooms;

        List<RoomType> availableTypes = new ArrayList<>();

        for (int i = 0; i < casualRooms; i++)
            availableTypes.add(RoomType.CASUAL);

        for (int i = 0; i < rankedRooms; i++)
            availableTypes.add(RoomType.COMPETITIVE);

        Collections.shuffle(availableTypes); // embaralha a lista para que os modos sejam distribuídos aleatoriamente

        int mapIndex = 0;
        for (RoomType type : availableTypes) {
            Map map = availableMaps.get(mapIndex);

            if (createArena(map, getType().getSlot(), type) == null) return false;

            mapIndex = (mapIndex + 1) % availableMaps.size();
        }

        Engine.getLogger().info("[" + getName() + "] Jogo iniciado com sucesso.");
        return true;
    }

    @Override
    public void disable() {
        Engine.getLogger().info("[" + getName() + "] Desligando dados...");

        getArenas().clear();

        Engine.getLogger().info("[" + getName() + "] O jogo foi interrompido.");
    }

    @Override
    public Arena createArena(Map map, Slot slot, RoomType type) {
        Instant now = Instant.now();

        // Gerando ID da sala
        int id = (getIdCounter().getAndIncrement() + 1);

        Arena arena = new Arena(id, this, map, slot, type);

        Engine.getLogger().info("[" + getName() + "/" + id + "] Iniciando arena...");

        String templateName = getName().toLowerCase() + "-" + map.getName().toLowerCase(),
                worldName = templateName + "-" + id;

        handleArenaData(templateName, worldName, arena, id, now);

        return arena;
    }

    @Override
    public Arena createArena(ArcadeRoute route) {
        Instant now = Instant.now();

        Map map = route.hasMap() ? getMap(route.getMapId()) : getRandomMap();

        if (map == null) {
            Engine.getLogger().severe("[Match Making] Erro ao gerar uma partida por requisição. Nenhum mapa foi encontrado!");
            return null;
        }

        int id = (getIdCounter().getAndIncrement() + 1);

        Arena arena = new Arena(id, this, map, getType().getSlot(), route.getType());

        Engine.getLogger().info("[Match Making - " + getName() + "/" + id + "] Gerando arena por requisição...");

        String templateName = getName().toLowerCase() + "-" + map.getName().toLowerCase(),
                worldName = templateName + "-" + id;

        handleArenaData(templateName, worldName, arena, id, now);

        return arena;
    }

    public void removeArena(Arena root) {
        root.getGenerators().clear();
        root.getTeams().clear();

        getArenas().remove(root);
    }

    public Arena copyArena(Arena root) {
        Instant now = Instant.now();

        int id = root.getId();

        Map map = root.getMap();

        Arena arena = new Arena(id, this, map, root.getSlot(), root.getType());

        Engine.getLogger().info("[" + getName() + "/" + id + "] Copiando arena...");

        String[] mapSplit = map.getName().split(" ");

        String mapName = mapSplit.length > 1 ? mapSplit[0] + "-" + mapSplit[1] : map.getName();

        String templateName = getName().toLowerCase() + "-" + mapName.toLowerCase(),
                worldName = templateName + "-" + id;

        handleArenaData(templateName, worldName, arena, id, now);

        return arena;
    }

    protected void handleArenaData(String template, String world, Arena arena, int id, Instant now) {
        ArcadeType arcade = arena.getArcade().getType();
        Slot slot = arena.getSlot();

        SlimeWorldApi.cloneWorldFromTemplate(SWMPlugin.getInstance(),
                template,
                world, () -> {
                    List<Team> teamList = arcade.name().contains("VERSUS")
                            ? arena.buildTeams(ChatColor.RED, ChatColor.BLUE)
                            : (slot.equals(Slot.TRIO) || slot.equals(Slot.QUARTET)
                            ? arena.buildTeams(ChatColor.RED, ChatColor.BLUE, ChatColor.GREEN, ChatColor.YELLOW)
                            : arena.buildTeams());

                    teamList.forEach(team -> team.setMaxPlayers(slot.ordinal()));

                    // Mat: Ordinal Slot => 1 (Verifica se é numero par) -> Se for, 8 * (1 + 1) = 2 / 2 -> 1, 8 * 1 = 8, MAX PLAYERS = 8, etc...
                    int minPlayers = !arcade.name().contains("VERSUS")
                            ? slot.equals(Slot.SOLO) ? 4 : slot.equals(Slot.DUO) ? 8 : slot.equals(Slot.TRIO) ? 6 : 12
                            : slot.getMaxPlayers();

                    // Solo / Quartet = 8 players, Duo = 16 players, Trio = 12 players
                    int maxPlayers = !arcade.name().contains("VERSUS")
                            ? slot.equals(Slot.DUO) ? 16 : slot.equals(Slot.TRIO) ? 12 : slot.equals(Slot.QUARTET) ? 16 : 8
                            : slot.getMaxPlayers();

                    arena.getTeams().addAll(teamList);

                    arena.setMinPlayers(1);
                    arena.setMaxPlayers(maxPlayers);

                    handleEntities(arena);

                    arena.setLoaded(true);

                    getArenas().add(arena);

                    Engine.getLogger().info("[" + getName() + "/" + id + "] Arena iniciada com sucesso. " +
                            "(Tempo médio: " + Util.formatInstant(now) + ")");
                });
    }

    public void checkAndGenerateArenas() {
        int totalArenas = getArenas().size();
        int occupiedArenas = (int) getArenas().stream().filter(room -> !room.isAvailable()).count();

        if (occupiedArenas >= (totalArenas / 2)) {
            final int NUM_ARENAS_TO_GENERATE = 6;

            final int CASUAL_ROOMS = 3; // Quantidade fixa de salas CASUAL
            final int COMPETITIVE_ROOMS = 3; // Quantidade fixa de salas COMPETITIVO

            List<RoomType> availableTypes = new ArrayList<>();

            // Adiciona as salas de CASUAL
            for (int i = 0; i < CASUAL_ROOMS; i++)
                availableTypes.add(RoomType.CASUAL);

            // Adiciona as salas de COMPETITIVO
            for (int i = 0; i < COMPETITIVE_ROOMS; i++)
                availableTypes.add(RoomType.COMPETITIVE);

            Collections.shuffle(availableTypes); // Embaralha a lista para distribuição aleatória

            Engine.getLogger().info("[" + getName() + "] Gerando +" + NUM_ARENAS_TO_GENERATE + " arenas...");

            int loaded = 0;
            for (RoomType type : availableTypes) {
                Map randomMap = getRandomMap();

                if (randomMap != null) {
                    createArena(randomMap, randomMap.getArcade().getSlots().get(0), type);
                    loaded++;
                }
            }

            if (loaded > 0)
                Engine.getLogger().info("[" + getName() + "] " + loaded + " arenas foram geradas.");
            else
                Engine.getLogger().warning("[" + getName() + "] Não foi possível gerar novas arenas!");
        }
    }

    @Override
    public Arena matchMaking(UUID sender, ArcadeRoute route) {
        Stream<Arena> arenas = getArenas()
                .stream()
                .filter(arena -> arena instanceof Arena && arena.getSlot().equals(route.getSlot()))
                .map(arena -> (Arena) arena);

        List<Arena> filteredArenas = arenas.toList();

        if (route.hasPreRequired() && !route.getArenaId().isEmpty())
            return filteredArenas.stream()
                    .filter(arena -> arena.isArcade(getType()) && arena.id().equalsIgnoreCase(route.getArenaId()) && arena.getMap().getId() == route.getMapId())
                    .findFirst()
                    .orElse(null);

        filteredArenas = filteredArenas.stream().filter(Room::isAvailable).toList();

        if (route.hasMap())
            filteredArenas = filteredArenas.stream().filter(arena -> arena.getMap().getId() == route.getMapId()).toList();

        if (route.getType() != null)
            filteredArenas = filteredArenas.stream().filter(arena -> arena.getType() == route.getType()).toList();

        return filteredArenas.stream().findFirst().orElseGet(() -> CompletableFuture.supplyAsync(() -> createArena(route)).join());
    }

    public void load(User user) {
        handleSidebar(user);
        handleHotbar(user);
    }

    public void handleSidebar(User user) {
        Arena arena = user.getArena();

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle((arena.isType(RoomType.CASUAL) ? "§b" : arena.isCustom() ? "§c" : "§5") + "§lBED WARS");

        sidebar.addRow("date", "§7" + DateUtil.getCurrentDate() + " §8" + arena.id()
                + (arena.isCustom() ? " (C)" : ""));

        sidebar.blankRow();

        // Renderizar scoreboard quando o jogo iniciou
        if (arena.isState(RoomState.PLAYING)) {
            Event event = arena.getEvent();

            if (event != null && event.isNotPhase(EventPhase.SUDDEN_DEATH)) {
                sidebar.addRow("next_event", "§ePróximo evento:");
                sidebar.addRow("event", " " + event.getPhase().getName() + " em §a" + TimeUtil.time(event.getTime()));

                sidebar.blankRow();
            }

            arena.renderSidebarTeams(user);

        } else {
            // Renderizar scoreboard quando o jogo ainda não iniciou

            sidebar.addRow("map", "Mapa: §a" + arena.getMap().getName());
            sidebar.addRow("mode", "Modo: §a" + arena.getArcade().getType().getName());

            sidebar.blankRow();
            arena.renderSidebarTime(sidebar);

            sidebar.addRow("players", "Jogadores: §a" + arena.getTotalPlayers() + "/" + arena.getMaxPlayers());
        }

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getProfile());
    }

    public void updateSidebar(User user) {

    }

    public void handleHotbar(User user) {
        Player player = user.getProfile().player();

        Arena arena = user.getArena();

        PlayerInventory inv = player.getInventory();

        if (arena.isState(RoomState.PLAYING)) {
            player.clearInventory();

            if (user.isPlayer()) {
                if (user.isState(PlayerState.PLAYING)) {
                    Team team = user.getTeam();

                    BukkitUtil.sendLeatherArmor(player, team.getRgb());

                    inv.setItem(0, new Item(Material.WOOD_SWORD).unbreakable());

                    if (team.hasSword())
                        team.getSword().applyEnchantment(player);

                    UserContext context = user.getContext();

                    BedWarsItem armor = context.getArmorItem();

                    if (armor != null) {
                        String name = armor.name().split("_")[1].toUpperCase();

                        inv.setLeggings(Item.of(Material.getMaterial(name + "_LEGGINGS")).unbreakable());
                        inv.setBoots(Item.of(Material.getMaterial(name + "_BOOTS")).unbreakable());
                    }

                    if (team.hasArmor())
                        team.getArmor().applyEnchantment(player);

                    if (context.getPickaxeItem() != null)
                        inv.addItem(Item.fromStack(context.getPickaxeItem().getStack()).unbreakable());

                    if (context.getAxeItem() != null)
                        inv.addItem(Item.fromStack(context.getAxeItem().getStack()).unbreakable());

                    // Haste
                    if (team.hasHaste())
                        Engine.getService().runTask(() -> team.getHaste().applyEnchantment(player), 5L);

                    // Shears
                    if (context.isPurchasedShears())
                        inv.addItem(new Item(Material.SHEARS).unbreakable());
                } else
                    sendDeathHotbar(player, arena);
            }

        } else {
            if (user.isPlayer() && arena.isPreGame()) {
                player.clearInventory();

                inv.setItem(0, new Item(Material.EMERALD)
                        .name("§aMenu do " + ServerType.BEDWARS.getName())
                        .interact(event -> new BedWarsMenu(event.getPlayer()).build()));

                // Itens da sala customizada
                if (arena.isCustom()) {
                    RoomCustom custom = arena.getCustom();

                    inv.setItem(custom.isAuthor(player.getUniqueId()) ? 3 : 4, Item.of(Material.NAME_TAG, "§aSelecionar time")
                            .interact(event -> new TeamSelectorMenu(event.getPlayer()).build()));

                    if (custom.isAuthor(player.getUniqueId()))
                        inv.setItem(5, Item.of(Material.BREWING_STAND_ITEM, "§aGerenciar sala §7(/menu)")
                                .interact(event -> event.getPlayer().performCommand("menu")));
                }

                inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar ao lobby")
                        .interact(event -> new ProfileCommandProcessMessage(event.getPlayer().getUniqueId(), "lobby", ProfileCommandProcessMessage.CommandServerType.PROXY).submit()));

            } else if (arena.isState(RoomState.ENDING))
                sendDeathHotbar(player, arena);
        }
    }

    protected void sendDeathHotbar(Player player, Arena arena) {
        PlayerInventory inv = player.getInventory();

        if (arena.isState(RoomState.PLAYING))
            inv.setItem(0, Item.of(Material.COMPASS, "§aTeleportador")
                    .interact(event -> new TeleportMenu(event.getPlayer()).build()));

        inv.setItem(7, Item.of(Material.PAPER, "§aJogar novamente")
                .interact(event -> new PlayAgainMenu(event.getPlayer()).build()));

        inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar ao lobby")
                .interact(event -> new ProfileCommandProcessMessage(event.getPlayer().getUniqueId(), "lobby", ProfileCommandProcessMessage.CommandServerType.PROXY).submit()));
    }

    public void handleDeath(Arena arena, User user, User killer, DeathCause cause) {
        Player player = user.getProfile().player();

        UserContext context = user.getContext();

        boolean hasKiller = killer != null;

        player.clearPotionEffects();

        if (player.getHealth() < player.getMaxHealth())
            player.setHealth(player.getMaxHealth());

        /* Restaurar Cooldown */
        manager.getCooldown().resetCooldown(player);

        /* Rebaixar as Picaretas / Machados */
        context.downGradePickaxe(player);
        context.downGradeAxe(player);

        user.setCombat(null);
        user.setDeaths();

        /* Caso for o abate final */
        final boolean finalKill = arena.isFinalKill(user);

        if (hasKiller) {
            Profile account = killer.getProfile();

            killer.setCombat(null);
            killer.setKills();

            /* Pegar minérios e enviar para o Killer */
            List<ItemStack> ores = new ArrayList<>();

            for (ItemStack content : player.getInventory().getContents()) {
                if (content != null && content.isOre())
                    ores.add(content);
            }

            Player target = account.player();

            if (!ores.isEmpty()) {
                ores.forEach(ore -> target.getInventory().addItem(ore));

                int iron = getItemAmount(player, Material.IRON_INGOT),
                        gold = getItemAmount(player, Material.GOLD_INGOT),
                        diamond = getItemAmount(player, Material.DIAMOND),
                        emerald = getItemAmount(player, Material.EMERALD);

                if (iron > 0)
                    target.sendMessage("§f+" + iron + " Ferros!");

                if (gold > 0)
                    target.sendMessage("§6+" + gold + " Ouros!");

                if (diamond > 0)
                    target.sendMessage("§b+" + diamond + " Diamantes!");

                if (emerald > 0)
                    target.sendMessage("§a+" + emerald + " Esmeraldas!");
            }

            if (finalKill) {
                BedMember member = killer.getMember();

                int xp = Engine.getRandom().ints(7, 15).findFirst().orElse(7) * 2;

                if (arena.isType(RoomType.CASUAL))
                    member.addInfoLevelXp(xp);
                else
                    member.addEloXp(xp);

                killer.setXpGain(xp);
                killer.setFinalKill();

                arena.verifyTop(TopType.FINAL_KILL, killer.getProfile().getId(), context.getFinalKill());

                account.send("§b+" + xp + " XP §7(Kill Final)");
            }

            updateSidebar(killer);
        }

        user.setState(finalKill ? PlayerState.DIED : PlayerState.RESPAWNING);

        if (finalKill) {
            Team team = user.getTeam();

            TitleAnimation.sendDefeatFrame(player, "", TimeUnit.SECONDS.toMillis(5));

            if (arena.getTeamUsers(team).isEmpty()) {
                arena.send("",
                        "§f§lTIME ELIMINADO §f» §cO " + team.getColor() + "Time " + team.getName() + "§c foi eliminado.",
                        "");

                arena.getUsers().forEach(target -> CompletableFuture.runAsync(() -> arena.updateSidebarTeams(target)));
            }

            if (arena.getAliveUsers().size() == 1) {
                arena.setWinner(arena.getTeamList().stream().filter(search -> !search.equals(team)).findFirst().orElse(null));

                arena.setState(RoomState.ENDING);
                return;
            }

            user.setTag(Tag.SPECTATOR.getBuilder());
            TagHandler.updateTag(user.getProfile());

            handleHotbar(user);
        }

        player.playSound(Sound.BLAZE_DEATH);

        sendDeathMessage(arena, user, killer, cause);

        /* Alterar Visibilidade */
        arena.hideAndShow(user);
    }

    /* Death Messages */
    private final List<String> voidByOtherMessages = Arrays.asList(
            "foi jogado no void por", "foi arremessado direto pro void por"
    ), voidMessages = Arrays.asList(
            "caiu no void", "sucumbiu no vazio", "tropeçou e caiu no void", "tentou nadar no limbo"
    ), normalMessages = Arrays.asList(
            "teve sua cabeça arrancada por", "foi humilhado por", "não aguentou", "foi morto por"
    );

    public void sendDeathMessage(Arena arena, User user, User killer, DeathCause cause) {
        if (cause.equals(DeathCause.NONE)) return;

        boolean hasKiller = killer != null;

        if (hasKiller) {
            Profile account = killer.getProfile();

            account.sound(Sound.SUCCESSFUL_HIT);
        }

        Profile account = user.getProfile();

        boolean finalKill = arena.isFinalKill(user);

        String normalMessage = normalMessages.get(Engine.getRandom().nextInt(normalMessages.size())),
                voidMessage = voidMessages.get(Engine.getRandom().nextInt(voidMessages.size())),
                voidByOtherMessage = voidByOtherMessages.get(Engine.getRandom().nextInt(voidByOtherMessages.size()));

        arena.send(user.getTeam().getColor() + account.getNickname() + " §7" +
                (!cause.equals(DeathCause.VOID) ? (hasKiller ? normalMessage + " " + killer.getTeam().getColor() + killer.getProfile().getNickname() : "morreu")
                        : (hasKiller ? voidByOtherMessage + " " + killer.getTeam().getColor() + killer.getProfile().getNickname() : voidMessage))
                + "§7." + (hasKiller && finalKill ? " §f§lKILL FINAL!" : "")
        );
    }

    public enum DeathCause {
        PLAYER, VOID, NONE
    }

    public void updateStatisticalData(Team winner, List<Team> losers) {
        if (winner != null) {
            for (UUID id : winner.getMembers()) {
                User user = (User) User.of(id);

                if (user == null) continue;

                BedMember member = user.getMember();

                Arena arena = user.getArena();

                BedStats stats = member.getStats(arena.getArcade().getType(), arena.getType());

                int gainXp = Engine.getRandom().ints(40, 140).findFirst().orElse(35);

                stats.setWins();
                stats.setWinStreak();

                if (arena.isType(RoomType.COMPETITIVE))
                    member.addEloXp(gainXp);
                else
                    member.addInfoLevelXp(gainXp);

                member.updateStats(stats);

                user.setXpGain(user.getXpGain() + gainXp);
                user.getProfile().send("§b+" + gainXp + " XP");
            }
        }

        if (losers != null && !losers.isEmpty()) {
            for (Team loser : losers) {
                for (UUID id : loser.getMembers()) {
                    User user = (User) User.of(id);

                    if (user == null) continue;

                    BedMember member = user.getMember();

                    Arena arena = user.getArena();

                    int lostXp = Engine.getRandom().ints(30, 45).findFirst().orElse(25);

                    handleDefeatStats(user);

                    if (arena.isType(RoomType.COMPETITIVE))
                        member.removeEloXp(lostXp);
                    else
                        member.removeInfoLevelXp(lostXp);

                }
            }
        }
    }

    public void handleDefeatStats(User user) {
        BedMember member = user.getMember();

        Arena arena = user.getArena();

        BedStats stats = member.getStats(arena.getArcade().getType(), arena.getType());

        int lostXp = Engine.getRandom().ints(30, 45).findFirst().orElse(25);

        stats.setDefeats();
        stats.setWinStreak(0);

        member.updateStats(stats);
    }

    public void handleEntities(Arena arena) {
        for (Team team : arena.getTeamList()) {
            Location shopNpcLocation = arena.getLocation("npc_shop_" + team.getTypeName().toLowerCase());

            if (shopNpcLocation != null) {
                HologramServer hologram = manager.getHologram().spawnServer("npc_shop_" + team.getTypeName().toLowerCase(), shopNpcLocation);

                hologram.setText(Arrays.asList(
                        team.getColor() + "§lLOJA",
                        "§7Clique para comprar!"
                ));
            }

            Location upgradeNpcLocation = arena.getLocation("npc_upgrade_" + team.getTypeName().toLowerCase());

            if (upgradeNpcLocation != null) {
                HologramServer hologram = manager.getHologram().spawnServer("npc_upgrade_" + team.getTypeName().toLowerCase(), upgradeNpcLocation);

                hologram.setText(Arrays.asList(
                        team.getColor() + "§lMELHORIAS",
                        "§7Clique para ver!"
                ));
            }
        }
    }
}
