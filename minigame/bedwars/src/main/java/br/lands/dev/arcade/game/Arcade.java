package br.lands.dev.arcade.game;

import br.lands.dev.arcade.structure.team.objects.forge.monitor.ForgeMonitor;
import com.grinderwolf.swm.plugin.SWMPlugin;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import br.lands.dev.arcade.BedWars;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.game.arena.context.objects.event.Event;
import br.lands.dev.arcade.game.arena.context.objects.event.phase.EventPhase;
import br.lands.dev.arcade.game.arena.context.objects.top.enums.TopType;
import br.lands.dev.arcade.menu.custom.team.TeamSelectorMenu;
import br.lands.dev.arcade.menu.game.play.PlayAgainMenu;
import br.lands.dev.arcade.menu.game.teleport.TeleportMenu;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.user.User;
import br.lands.dev.arcade.user.context.UserContext;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.ArcadeHandler;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.custom.RoomCustom;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.arcade.slime.SlimeWorldApi;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.BedWarsMenu;
import br.lands.dev.engine.bukkit.service.manager.Manager;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.stats.BedStats;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.TimeUtil;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.github.paperspigot.Title;

import java.io.File;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import static br.lands.dev.engine.util.list.bukkit.BukkitUtil.getItemAmount;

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
    public String getName() {
        return getType().name().contains("VERSUS")
                ? getType().getSlot().name()
                : getType().getTypes().contains(RoomType.RANKED)
                ? "Ranked"
                : super.getName();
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

        int minRooms = getMinRooms();

        int mapIndex = 0;
        for (int index = 0; index < minRooms; index++) {
            Map map = availableMaps.get(mapIndex);

            if (map == null) continue;

            if (createArena(map, getType().getSlot(), getType().getTypes().get(0)) == null)
                return false;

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
        int id = (getIdCounter().getAndIncrement() + 1);

        Engine.getLogger().info("[" + getName() + "/" + id + "] Gerando arena...");

        Arena arena = new Arena(id, this, map, slot, type);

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

        Arena arena = new Arena(id, this, map, getType().getSlot(), getType().getTypes().get(0));

        Engine.getLogger().info("[Match Making - " + getName() + "/" + id + "] Gerando arena por requisição...");

        buildData(id, arena);

        return arena;
    }

    public void removeArena(Arena root) {
        root.getGenerators().clear();
        root.getTeams().clear();

        root.getTeamList().forEach(Team::removeChestsHologram);

        getArenas().remove(root);
    }

    public Arena copyArena(Arena origin) {
        int id = origin.getId();

        Map map = origin.getMap();

        Engine.getLogger().info("[" + getName() + "/" + id + "] Copiando arena...");

        Arena arena = new Arena(id, origin.getArcade(), map, origin.getSlot(), origin.getType());

        buildData(id, arena);

        return arena;
    }

    protected void buildData(int id, Arena arena) {
        Instant start = Instant.now();

        Slot slot = arena.getSlot();

        String templateName = arena.getWorldNameBuilder().build(false);

        String worldName = templateName + "-" + id;

        SlimeWorldApi.cloneWorldFromTemplate(SWMPlugin.getInstance(),
                templateName,
                worldName, () -> {

                    boolean competitive = arena.isType(RoomType.RANKED);

                    List<Team> teamList = arena.isVersus()
                            ? arena.buildTeams(ChatColor.RED, ChatColor.BLUE)
                            : (slot.equals(Slot.TRIO) || slot.equals(Slot.QUARTET) || competitive
                            ? arena.buildTeams(ChatColor.RED, ChatColor.BLUE, ChatColor.GREEN, ChatColor.YELLOW)
                            : arena.buildTeams());

                    teamList.forEach(team -> {
                        team.setMaxPlayers(slot.ordinal());

                        team.handleChests();
                    });

                    int minPlayers;
                    if (competitive) {
                        int playersPercent = (int) Math.ceil(teamList.size() * 0.8); // 80%

                        minPlayers = playersPercent * (slot.getMaxPlayers() / 2);
                    } else if (!arena.isVersus()) {
                        minPlayers = switch (slot) {
                            case SOLO -> 4;
                            case DUO -> 8;
                            case TRIO -> 6;
                            default -> 12;
                        };
                    } else {
                        minPlayers = slot.getMaxPlayers();
                    }

                    int maxPlayers;
                    if (competitive) {
                        maxPlayers = slot.getMaxPlayers() * 2;
                    } else if (!arena.isVersus()) {
                        maxPlayers = switch (slot) {
                            case DUO, QUARTET -> 16;
                            case TRIO -> 12;
                            default -> 8;
                        };
                    } else {
                        maxPlayers = slot.getMaxPlayers();
                    }

                    arena.getTeams().addAll(teamList);

                    arena.setMinPlayers(minPlayers);
                    arena.setMaxPlayers(maxPlayers);

                    handleEntities(arena);

                    arena.setLoaded(true);

                    ForgeMonitor.startMonitoring(arena);

                    getArenas().add(arena);

                    Engine.getLogger().info("[" + getType().getName() + "/" + id + "] Arena gerada com sucesso. (Tempo: " + Util.formatInstant(start) + ")");
                });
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
                    .filter(arena -> arena.isArcade(getType())
                                     && arena.id().equalsIgnoreCase(route.getArenaId())
                                     && arena.getMap().getId() == route.getMapId())
                    .findFirst()
                    .orElse(null);

        filteredArenas = filteredArenas.stream().filter(Room::isAvailable).toList();

        if (route.hasMap())
            filteredArenas = filteredArenas.stream().filter(arena -> arena.getMap().getId() == route.getMapId()).toList();

        if (route.getType() != null)
            filteredArenas = filteredArenas.stream().filter(arena -> arena.getType() == route.getType()).toList();

        return filteredArenas.stream()
                .max(Comparator.comparingInt(Arena::getTotalPlayers))
                .orElseGet(() -> CompletableFuture.supplyAsync(() -> createArena(route)).join());
    }

    public void load(User user) {
        Player player = user.getPlayer();
        player.setGameMode(GameMode.SURVIVAL);
        handleSidebar(user);
        handleHotbar(user);
    }

    public void handleSidebar(User user) {
        Arena arena = user.getArena();

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle(" " + (arena.isType(RoomType.CASUAL) ? "§b" : arena.isCustom() ? "§c" : "§b") + "§lBED WARS" + (arena.getArcade().getType().name().contains("RANKED") ? ": RANKED" : "") + " ");

        sidebar.addRow("date", "§8" + arena.id()
                               + (arena.isCustom() ? " (C)" : ""));

        sidebar.blankRow();

        // Renderizar scoreboard quando o jogo iniciou
        if (arena.isState(RoomState.PLAYING)) {
            Event event = arena.getEvent();

            if (event != null && event.isNotPhase(EventPhase.SUDDEN_DEATH)) {
                sidebar.addRow("event", event.getPhase().getName() + " em §a" + TimeUtil.time(event.getTime()));

                sidebar.blankRow();
            }

            arena.renderSidebarTeams(user);

        } else {
            // Renderizar scoreboard quando o jogo ainda não iniciou

            sidebar.addRow("map", "Mapa: §a" + arena.getMap().getName());
            sidebar.addRow("mode", "Modo: §a" + arena.getArcade().getType().getName());

            sidebar.blankRow();
            arena.renderSidebarTime(sidebar);

            sidebar.addRow("players", "Players: §a" + arena.getTotalPlayers() + "/" + arena.getMaxPlayers());
            sidebar.addRow("winstreak", "Winstreak: §7" + Util.formatNumber(user.getMember().getTotalWinstreak(getType())));
        }

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getAccount());
    }

    public void updateSidebar(User user) {

    }

    public void handleHotbar(User user) {
        Player player = user.getAccount().player();

        Arena arena = user.getArena();

        PlayerInventory inv = player.getInventory();

        if (arena.isState(RoomState.PLAYING)) {
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);

            if (user.isPlayer()) {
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
                    Engine.getExecutor().sync(() -> team.getHaste().applyEnchantment(player), 5L);

                // Shears
                if (context.isPurchasedShears())
                    inv.addItem(new Item(Material.SHEARS).unbreakable());
            } else
                sendDeathHotbar(player, arena);

        } else {
            if (user.isPlayer() && arena.isPreGame()) {
                player.getInventory().clear();
                player.getInventory().setArmorContents(null);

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
                        .interact(event -> new AccountCommandProcessMessage(event.getPlayer().getUniqueId(), "lobby", AccountCommandProcessMessage.CommandServerType.PROXY).submit()));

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
                .interact(event -> new AccountCommandProcessMessage(event.getPlayer().getUniqueId(), "lobby", AccountCommandProcessMessage.CommandServerType.PROXY).submit()));
    }

    public void handleDeath(Arena arena, User user, User killer, DeathCause cause) {
        Player player = user.getAccount().player();

        UserContext context = user.getContext();

        boolean hasKiller = killer != null;

        for (PotionEffect effect : player.getActivePotionEffects())
            player.removePotionEffect(effect.getType());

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
            Account account = killer.getAccount();

            killer.setCombat(null);
            killer.setKills();

            /* Pegar minérios e enviar para o Killer */
            List<ItemStack> ores = new ArrayList<>();

            for (ItemStack content : player.getInventory().getContents()) {
                if (content != null && (content.getType().name().contains("ORE") || content.getType().equals(Material.EMERALD) || content.getType().equals(Material.DIAMOND) || content.getType().name().contains("INGOT")))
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
                int xp = 100;

                killer.setXpGain(xp);
                killer.setFinalKill();

                arena.verifyTop(TopType.FINAL_KILL, killer.getAccount().getId(), killer.getFinalKill());

                account.send("§b+" + xp + " XP §7(Kill Final)");
            } else {

                int xp = 20;

                killer.setXpGain(xp);

                account.send("§b+" + xp + " XP's");
            }

            updateSidebar(killer);
        }

        user.setState(finalKill ? PlayerState.DIED : PlayerState.RESPAWNING);

        sendDeathMessage(arena, user, killer, cause);

        /* Alterar Visibilidade */
        arena.hideAndShow(player);

        if (finalKill) {
            Team team = user.getTeam();

            player.sendTitle(new Title(
                    "§c§lVOCÊ MORREU!",
                    "§7Você não pode mais renascer.",
                    0,
                    60,
                    70
            ));

            user.setTag(Tag.SPECTATOR.getBuilder());
            TagHandler.updateTag(user.getAccount());

            handleHotbar(user);

            if (arena.getTeamUsers(team).isEmpty()) {
                arena.send("",
                        "§f§lTIME ELIMINADO §f» §cO " + team.getColor() + "Time " + team.getName() + "§c foi eliminado.",
                        "");

                arena.sound(Sound.EXPLODE);

                arena.getUsers().forEach(target -> CompletableFuture.runAsync(() -> arena.updateSidebarTeams(target)));
            }

            if (arena.getAliveUsers().size() == 1) {
                handleHotbar(user);

                Team winner = hasKiller
                        ? killer.getTeam()
                        : arena.getAliveTeams().stream().findFirst().orElse(null);

                arena.setWinner(winner);

                arena.setState(RoomState.ENDING);
                return;
            }
        }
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
            Account account = killer.getAccount();

            account.sound(Sound.NOTE_PLING, 2, 2);
        }

        Account account = user.getAccount();

        boolean finalKill = arena.isFinalKill(user);

        String normalMessage = normalMessages.get(Engine.getRandom().nextInt(normalMessages.size())),
                voidMessage = voidMessages.get(Engine.getRandom().nextInt(voidMessages.size())),
                voidByOtherMessage = voidByOtherMessages.get(Engine.getRandom().nextInt(voidByOtherMessages.size()));

        arena.send(user.getTeam().getColor() + account.getNickname() + " §7" +
                   (!cause.equals(DeathCause.VOID) ? (hasKiller ? normalMessage + " " + killer.getTeam().getColor() + killer.getAccount().getNickname() : "morreu")
                           : (hasKiller ? voidByOtherMessage + " " + killer.getTeam().getColor() + killer.getAccount().getNickname() : voidMessage))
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

                int gainXp = 350;

                stats.setWins();
                stats.setWinStreak();

                member.updateStats(stats);

                user.setXpGain(gainXp);
                user.getAccount().send("§b+" + gainXp + " XP §7(Ganhador)");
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

                    if (arena.isType(RoomType.RANKED))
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

        stats.setDefeats();
        stats.setWinStreak(0);

        member.updateStats(stats);
    }

    public void handleEntities(Arena arena) {

        String subTitle = "§7Clique para ver mais.";

        for (Team team : arena.getTeamList()) {
            Location shopNpcLocation = arena.getLocation("npc_shop_" + team.getTypeName().toLowerCase());

            if (shopNpcLocation != null) {
                HologramServer hologram = manager.getHologram().spawnServer("npc_shop_" + team.getTypeName().toLowerCase(), shopNpcLocation);

                hologram.setText(List.of(team.getColor() + ChatColor.BOLD.toString() + "LOJA", subTitle));
            }

            Location upgradeNpcLocation = arena.getLocation("npc_upgrade_" + team.getTypeName().toLowerCase());

            if (upgradeNpcLocation != null) {
                HologramServer hologram = manager.getHologram().spawnServer("npc_upgrade_" + team.getTypeName().toLowerCase(), upgradeNpcLocation);

                hologram.setText(List.of(team.getColor() + ChatColor.BOLD.toString() + "MELHORIAS", subTitle));
            }
        }
    }
}
