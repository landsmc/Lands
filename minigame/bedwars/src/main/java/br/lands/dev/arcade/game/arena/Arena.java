package br.lands.dev.arcade.game.arena;

import br.lands.dev.engine.bukkit.service.user.UserModel;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.context.ArenaData;
import br.lands.dev.arcade.game.arena.context.objects.event.Event;
import br.lands.dev.arcade.game.arena.context.objects.event.phase.EventPhase;
import br.lands.dev.arcade.game.arena.context.objects.top.Top;
import br.lands.dev.arcade.game.arena.context.objects.top.enums.TopCategory;
import br.lands.dev.arcade.game.arena.context.objects.top.enums.TopType;
import br.lands.dev.arcade.game.arena.context.objects.top.user.TopUser;
import br.lands.dev.arcade.game.arena.context.state.ArenaStateProvider;
import br.lands.dev.arcade.menu.shop.ShopMenu;
import br.lands.dev.arcade.menu.upgrade.UpgradeMenu;
import br.lands.dev.arcade.structure.generator.objects.level.GeneratorLevel;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.arcade.structure.generator.objects.type.ore.OreGenerator;
import br.lands.dev.arcade.structure.generator.objects.type.ore.list.DiamondGenerator;
import br.lands.dev.arcade.structure.generator.objects.type.ore.list.EmeraldGenerator;
import br.lands.dev.arcade.structure.leaderboard.BedLevelLeaderboard;
import br.lands.dev.arcade.structure.leaderboard.BedWinstreakLeaderboard;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.structure.team.objects.forge.Forge;
import br.lands.dev.arcade.user.User;
import br.lands.dev.arcade.user.context.UserContext;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.api.arcade.objects.room.map.area.Cuboid;
import br.lands.dev.engine.api.arcade.objects.room.map.location.SyntheticLocation;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPresetType;
import br.lands.dev.engine.api.arcade.objects.room.world.WorldNameBuilder;
import br.lands.dev.engine.api.arcade.slime.SlimeWorldApi;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.api.reconnect.Reconnect;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.api.npc.list.client.NpcClient;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import br.lands.dev.engine.bukkit.event.list.arcade.ArcadeArenaEnterEvent;
import br.lands.dev.engine.bukkit.util.firework.FireworkApi;
import br.lands.dev.engine.bukkit.util.player.PlayerUtil;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedShop;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedSkin;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list.Default;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list.Mirror;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list.Random;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.profile.ProfileType;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.util.list.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Getter
public class Arena extends Room {

    private final ArenaData data;

    private final boolean isVersus;

    public Arena(int id, Arcade arcade, Map map, Slot slot, RoomType type) {
        super(id, arcade, map, slot, type);

        this.data = new ArenaData();

        this.isVersus = arcade.getType().name().contains("VERSUS");
    }

    @Override
    public WorldNameBuilder getWorldNameBuilder() {
        // Ex: Versus ficará versus-solo-ocean,
        // Outros modos ficaram: casual-solo-ocean, ranked-solo-ocean, etc

        String identifier = (isVersus
                ? "versus-"
                : !getType().equals(RoomType.CUSTOM) ? getType().name() + "-" : "")
                + (getType() == RoomType.RANKED ? getArcade().getType().getSlot().name() : getArcade().getName());

        return new WorldNameBuilder(
                identifier,
                getMap().getName(),
                getId()
        );
    }

    public void unload() {
        for (Team team : getTeamList()) {
            if (team.getForge() != null) {
                team.getForge().cleanup();
            }
        }

        getUsers().forEach(user -> user.getAccount().redirectToLobby());

        if (getPlayers().isEmpty()) {
            Arcade arcade = getArcade();

            SlimeWorldApi.unloadWorld(getWorld(), () -> arcade.removeArena(this));
        }
    }

    public void reload(Player author) {
        Arcade arcade = getArcade();

        Arena arena = arcade.createArena(getMap(), getSlot(), getType());

        arena.setCustom(getCustom());

        Engine.getExecutor().sync(() -> {
            if (arena.getWorld() != null) {
                send("§b" + author.getName() + "§e reiniciou a sala.");

                getUsers().forEach(user -> {
                    user.setArena(arena);

                    arena.onEnter(user.getPlayer());
                });

                if (getPlayers().isEmpty())
                    SlimeWorldApi.unloadWorld(getWorld(), () -> arcade.removeArena(this));
            }
        }, 10L);
    }

    public void handleLeaderboards(Player player) {
        CompletableFuture.runAsync(() -> {
            Location winStreakLocation = getLocation("leaderboard_winstreak"),
                    levelLocation = getLocation("leaderboard_level");

            if (winStreakLocation != null)
                new BedWinstreakLeaderboard(getArcade().getType(), player, winStreakLocation
                        .clone().add(0, 2.5, 0)).handle();

            if (levelLocation != null)
                new BedLevelLeaderboard(player, levelLocation
                        .clone().add(0, 2.5, 0)).handle();
        });
    }

    @Override
    public void onEnter(Player player) {
        User user = (User) User.of(player.getUniqueId());

        UserContext context = user.getContext();

        Arcade arcade = user.getArcade();

        Account account = user.getAccount();

        Arena arena = user.getArena();

        if (arena != null && !arena.equals(this)) {
            arena.onQuit(player);

            user.setArena(this);
        }

        user.setTeam(null);

        user.setTag(!user.isPlayer() ? Tag.SPECTATOR.getBuilder() : account.getTag());

        getPlayers().add(player);

        user.reset();

        PlayerUtil.refresh(player);

        player.getEnderChest().clear();

        Location spawn = getLocation("spawn");

        if (user.isPlayer()) {
            /* Lidar com reconexão */
            if (context.hasReconnect()) {
                Reconnect reconnect = context.getReconnect();

                Team team = getTeamList().stream()
                        .filter(search -> search.getCodeId().equalsIgnoreCase(reconnect.getTeamId()))
                        .findFirst()
                        .orElse(null);

                if (team != null) {
                    team.setBedExpiresAt(-1L);

                    user.setTeam(team);

                    Tag tag = Tag.getColored(team.getColor());

                    if (tag == null || !team.hasBed())
                        tag = Tag.SPECTATOR;

                    team.getMembers().add(player.getUniqueId());

                    player.teleport(team.getSpawn().clone().add(0, 20, 0));

                    if (team.hasBed())
                        user.setState(PlayerState.RESPAWNING);
                    else {
                        user.setState(PlayerState.DIED);

                        player.sendMessage("§cO seu time foi eliminado.");

                        account.title("§c§lVOCÊ MORREU!", "§eO seu time foi eliminado!");
                    }

                    user.setTag(tag.getBuilder());

                    handleEntities(user);
                }

                Engine.getReconnectData().delete(player.getUniqueId());
            } else {
                user.setState(PlayerState.PLAYING);

                if (!user.isFirstLogin())
                    player.teleport(spawn);
            }

            TagBuilder tag = user.getTag();

            if (context.hasReconnect())
                getUsers().forEach(this::updateSidebarTeams);

            if (!user.isState(PlayerState.DIED))
                send(tag.getColor() + account.getNickname()
                        + (!context.hasReconnect()
                        ? "§e entrou na sala. (§b" + getTotalPlayers() + "§e/§b" + getMaxPlayers() + "§e)"
                        : "§e reconectou."));

        } else {
            if (user.getRoute().isState(PlayerState.VANISH))
                VanishHandler.force(player);

            System.out.println("[Arena - " + id() + "] " + player.getName() + " entrou na sala (VANISHER).");

            player.teleport(spawn);
        }

        PlayerUtil.removeLifeBar(player);

        System.out.println("[Arena - " + id() + "] " + player.getName() + " entrou na sala.");

        if (user.isFirstLogin())
            Engine.getExecutor().sync(() -> hideAndShow(player), 5L);
        else
            hideAndShow(player);

        arcade.load(user);

        account.title("");

        account.setArcadeRoute(this, "", user.getState());

        BukkitEngine.getManager().getCooldown().resetCooldown(player);

        if (isState(RoomState.WAITING) && user.isState(PlayerState.PLAYING))
            handleLeaderboards(player);

        if (account.hasParty() && account.getParty().isChief(player.getUniqueId()) && user.isState(PlayerState.PLAYING))
            new ArcadeArenaEnterEvent(this, player, user.getRoute()).call();
    }

    @Override
    public void onQuit(Player player) {
        User user = (User) User.of(player.getUniqueId());

        getPlayers().remove(player);

        if (user.isPlayer() && !user.isState(PlayerState.DIED)) {
            Team team = user.getTeam();

            if (team != null) {
                team.getMembers().remove(player.getUniqueId());

                if (isState(RoomState.WAITING)) {

                    send(team.getColor() + player.getName() + "§e saiu da sala. %s (§b%s§e/§b%s§e)".formatted(
                            id(),
                            getTotalPlayers(), getMaxPlayers()
                    ));

                } else if (isState(RoomState.PLAYING)) {

                    if (user.isParcialPlayer()) {
                        Engine.getExecutor().sync(() -> {
                            boolean hasReconnect = Engine.getReconnectData().of(player.getUniqueId()) != null;

                            send(team.getColor() + player.getName() + "§e desconectou." +
                                    (hasReconnect ? " Quebre a cama dele para evitar que renasça." : ""));

                            // Tem reconexão/cama, e os membros ficaram vazios, adicionar expiração para a cama
                            if (team.getMembers().isEmpty() && team.hasBed()) {
                                if (hasReconnect) {
                                    team.setBedExpiresAt(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(1));
                                } else {
                                    team.destructBed();

                                    getArcade().handleDefeatStats(user);
                                }

                                getUsers().forEach(this::updateSidebarTeams);
                            }
                        }, 3L);
                    }
                }
            }
        }

        BukkitEngine.getManager().getHologram().removeClients(player);
    }

    @Override
    public void handleTimer() {
        if (isState(RoomState.WAITING) && canBeCount())
            setState(RoomState.STARTING);

        if (isState(RoomState.STARTING)) {
            // Pode contabilizar
            if (canBeCount()) {
                if (isFull() && getTime() > 10)
                    setTime(10);

                setTime(getTime() - 1);

                final int time = getTime();

                if (time == 10) {
                    title("§c§l" + getTime(), "§csegundos!");

                    sound(Sound.CLICK);
                }

                if (time <= 5 && time >= 1) {
                    send("§eA partida inicia em §c" + time + "§e segundo" + (time > 1 ? "s" : "") + "!");
                    title((time <= 3 ? "§a" : "§c") + time, "§ePrepare-se!");

                    sound(Sound.CLICK);
                }

                if (time <= 0)
                    setState(RoomState.PLAYING);
            } else if (!isCustom())
                setState(RoomState.WAITING);
        }

        if (isState(RoomState.PLAYING)) {
            setFullTime(getFullTime() + 1);

            if (getPlayers().isEmpty()) {
                setState(RoomState.RESET);
                return;
            }

            /* Verificar camas */
            checkTeamBeds();

            if (hasNecessaryPlayers()) {
                /* Atualizar geradores */
                updateGenerators();

                /* Gerenciando eventos */
                Event event = getEvent();

                if (data.isCounterEnabled()) {
                    if (event != null) {
                        int eventTime = event.getTime();

                        if (eventTime > 0)
                            event.setTime(eventTime - 1);

                        if (eventTime == 0) {
                            event.handle(this);

                            updateEventSidebar(event);
                        } else
                            updateEventSidebar(event);
                    }
                }

                /* Verificando estado dos jogadores */
                for (Player player : getPlayers()) {
                    User user = (User) User.of(player.getUniqueId());

                    if (user == null || user.getState() != PlayerState.RESPAWNING) continue;

                    Account account = user.getAccount();

                    Arcade arcade = user.getArena().getArcade();

                    int time = user.getRespawnTime();

                    if (time <= 0) {
                        user.setState(PlayerState.PLAYING);

                        account.sound(Sound.LEVEL_UP);
                        account.title("", "§aRenasceu!");

                        arcade.handleHotbar(user);

                        hideAndShow(player);

                        Location spawn = user.getTeam().getSpawn();
                        if (spawn != null) player.teleport(spawn);

                        continue;
                    }

                    user.setRespawnTime(time - 1);

                    if (time <= 5) {
                        account.title("§c§lVOCÊ MORREU!", "§eRenascendo em §c" + time + "§e segundo" + (time > 1 ? "s" : "") + "!");

                        account.send("§c" + time + "...");
                        account.sound(Sound.WOOD_CLICK);
                    }
                }
            } else {
                send("§4§lAVISO: §cNão há jogadores suficientes para continuar a partida!");

                // Buscando por time vencedor
                // O time precisa ter pelo menos 1 membro alocado
                Team winner = getTeamList().stream()
                        .filter(team -> !team.getMembers().isEmpty())
                        .findFirst()
                        .orElse(null);

                setWinner(winner);
                setState(RoomState.ENDING);
            }
        }

        if (isState(RoomState.ENDING)) {
            setTime(getTime() - 1);

            if (getTime() <= 0 || getPlayers().isEmpty())
                setState(RoomState.RESET);

            if (hasWinner())
                getWinner().getPlayers().forEach(player -> Engine.getExecutor().sync(() -> FireworkApi.random(player.getLocation())));
        }

        getAllUsers().forEach(user -> updateSidebarTime(user.getSidebar()));
    }

    public boolean hasNecessaryPlayers() {
        Slot slot = getSlot();

        int totalPlayers = getTotalPlayers();

        if (totalPlayers <= 1) return false;

        return getAliveTeams().size() > 1;
//        return switch (slot) {
//            case SOLO -> true;
//            case DUO, TRIO, QUARTET -> getAliveTeams().size() > 1;
//            default -> false;
//        };
    }

    protected void updateEventSidebar(Event event) {
        EventPhase phase = event.getPhase();

        // Atualizar na scoreboard
        getAllUsers().forEach(user -> {
            Sidebar sidebar = user.getSidebar();

            if (sidebar != null)
                sidebar.updateRow("event", phase.getName() + " em §a" + TimeUtil.time(event.getTime()));
        });
    }

    public void chat(ChatType type, User user, String message) {
        Account account = user.getAccount();

        BedMember member = user.getMember();

        String rank = (member.isProfile(ProfileType.RANKED) ? member.getElo().getChat() : member.getLevelId()) + " ";

        Team team = user.getTeam();

        Medal medal = account.getMedal();

        String prefix = !user.isState(PlayerState.PLAYING) ? "§7[MORTO] " : "";

        if (type.equals(ChatType.TEAM)) {
            List<User> usersToSend = user.isState(PlayerState.PLAYING)
                    ? getTeamUsers(team)
                    : getAllUsers().stream().filter(search -> !search.isState(PlayerState.PLAYING)).toList();

            usersToSend.forEach(teamMember -> {
                Player player = teamMember.getPlayer();

                if (player != null) {
                    String m = (!user.isState(PlayerState.DIED) ? team.getBrackets() + " " : "")
                            + prefix
                            + (!medal.isNone() ? medal.getColoredSymbol() + " " : "")
                            + rank
                            + account.getTag().getByPrefix(teamMember.getAccount().getTagPrefix())
                            + account.getNickname()
                            + ": §f" + message;

                    player.sendMessage(m);
                    getAllUsers().stream()
                            .filter(UserModel::isSpectator)
                            .forEach(u -> u.getPlayer().sendMessage(m));
                }
            });

        } else {
            List<User> usersToSend = user.isState(PlayerState.PLAYING)
                    ? getUsers()
                    : getAllUsers().stream().filter(search -> !search.isState(PlayerState.PLAYING)).toList();

            usersToSend.forEach(target -> {
                Player player = target.getPlayer();

                if (player != null)
                    player.sendMessage(
                            (!isSlot(Slot.SOLO) ? "§6[G] " : "") +
                                    (team != null && isState(RoomState.PLAYING) ?
                                            (!user.isState(PlayerState.DIED) ? team.getBrackets() + " " : "") : "")
                                    + prefix + rank + account.getTag().getByPrefix(target.getAccount().getTagPrefix())
                                    + account.getNickname() + ": §f" + message
                    );
            });
        }
    }

    public enum ChatType {
        TEAM, GLOBAL
    }

    public Arcade getArcade() {
        return (Arcade) super.getArcade();
    }

    @Override
    public void setState(RoomState state) {
        if (isState(state)) return;

        super.setState(state);
        ArenaStateProvider.execute(this, state);
    }

    @Override
    public boolean canBeCount() {
        return data.isCounterEnabled() && getTotalPlayers() >= getMinPlayers();
    }

    public boolean isProtectedArea(Location center) {
        // Verificando se está tentando na região dos geradores
        for (OreGenerator generator : getGenerators()) {
            Location location = generator.getLocation();

            if (location != null && center.getWorld().getName().equalsIgnoreCase(location.getWorld().getName()) && center.distance(location) <= 3)
                return true;
        }

        // Verificando se está tentando no spawn de algum time
        JsonObject area = getMap().getConfig().get("area_protection").getAsJsonObject();

        int frontAndBack = area.get("frontAndBack").getAsInt(),
                up = area.get("up").getAsInt(),
                side = area.get("side").getAsInt();

        for (Team team : getTeamList()) {
            Location base = team.getSpawn();

            SyntheticLocation synthetic = getSynthetic(team.getTypeName().toLowerCase() + "_spawn");

            boolean axisX = synthetic != null && synthetic.isAxisX();

            if (Cuboid.isProtectedArea(base, center, frontAndBack, up, side, axisX))
                return true;
        }

        return false;
    }

    public void handleEntities(User user) {
        Player player = user.getPlayer();

        BedMember member = user.getMember();

        Account account = user.getAccount();

        Team userTeam = user.getTeam();

        /* Iniciando NPCs das outras ilhas */
        for (Team team : getTeamList()) {
            if (team.equals(userTeam)) continue;

            BedSkin skin = BedSkin.of(team.getName());

            handleTeamNpc(player, team, skin.getValue(), skin.getSignature());
        }

        /* Iniciando NPCs da ilha do jogador */
        String value, signature;

        SellerCollectible seller = (SellerCollectible) member.getActiveCollectible(BedCollectibleType.SELLER_SKIN);

        if (seller != null && seller.isNotEqual(Default.class)) {
            if (!seller.isNotEqual(Random.class)) {
                seller = (SellerCollectible) member.getRandomCollectible(BedCollectibleType.SELLER_SKIN);

                if (seller == null)
                    seller = (SellerCollectible) member.getCollectible(BedCollectibleType.SELLER_SKIN, "Default");
            }

            value = seller.isNotEqual(Mirror.class) ? seller.getValue() : account.getSkin().getValue();
            signature = seller.isNotEqual(Mirror.class) ? seller.getSignature() : account.getSkin().getSignature();
        } else {
            BedSkin bedSkin = BedSkin.of(userTeam.getName());

            value = bedSkin.getValue();
            signature = bedSkin.getSignature();
        }

        handleTeamNpc(player, userTeam, value, signature);
    }

    protected void handleTeamNpc(Player player, Team team, String value, String signature) {
        Location shopLocation = getLocation("npc_shop_" + team.getTypeName().toLowerCase());

        if (shopLocation != null) {
            NpcClient shop = getArcade().getManager().getNpc().spawnClient(player, shopLocation, value, signature);

            shop.setTouch((target, action) -> {
                if (ableToInteract(target))
                    new ShopMenu(target, BedShop.FAVORITE).build();
            });

            shop.display();
        }

        Location upgradeLocation = getLocation("npc_upgrade_" + team.getTypeName().toLowerCase());

        if (upgradeLocation != null) {
            NpcClient upgrade = getArcade().getManager().getNpc().spawnClient(player, upgradeLocation, value, signature);

            upgrade.setTouch((target, action) -> {
                if (ableToInteract(target))
                    new UpgradeMenu(target).build();
            });

            upgrade.display();
        }
    }

    protected boolean ableToInteract(Player player) {
        User user = (User) User.of(player.getUniqueId());

        return user != null && user.isPlayer() && user.isState(PlayerState.PLAYING);
    }

    public Event getEvent() {
        return data.getEvent();
    }

    public List<Team> getTeamList() {
        return getTeams().stream().map(team -> (Team) team).collect(Collectors.toList());
    }

    @Override
    public Team buildTeam(TeamPresetType preset) {
        Location location = getLocation(preset.name().toLowerCase() + "_spawn");

        if (location == null)
            location = getLocation(preset.getName().toLowerCase() + "_spawn");

        return new Team(preset, this, location, getSlot().getMaxPlayers() / 2);
    }

    public List<Team> buildTeams() {
        return Arrays.stream(TeamPresetType.values())
                .sorted(Comparator.comparingInt(Enum::ordinal))
                .map(this::buildTeam)
                .collect(Collectors.toList());
    }

    public List<Team> buildTeams(ChatColor... colors) {
        List<Team> teamList = buildTeams();

        if (colors == null || colors.length == 0)
            return teamList;

        Set<ChatColor> colorSet = new HashSet<>(Arrays.asList(colors));

        return teamList.stream()
                .filter(team -> colorSet.contains(team.getColor()))
                .collect(Collectors.toList());
    }

    public Team getTeam(Location bedLocation) {
        return getTeamList().stream().filter(team -> team.isYourBed(bedLocation)).findFirst().orElse(null);
    }

    public List<Team> getAliveTeams() {
        return getTeamList().stream().filter(team -> !team.isDead()).collect(Collectors.toList());
    }

    public List<User> getAllUsers() {
        return User.getList().stream().filter(user -> isPlayer(user.getAccount().getId()))
                .map(user -> (User) user).collect(Collectors.toList());
    }

    public List<User> getUsers() {
        return User.getList().stream()
                .filter(user -> user != null && user.isParcialPlayer() && isPlayer(user.getAccount().getId()))
                .map(user -> (User) user)
                .collect(Collectors.toList());
    }

    public List<User> getAliveUsers() {
        return getUsers().stream().filter(user -> user.isState(PlayerState.PLAYING)).collect(Collectors.toList());
    }

    public List<User> getAliveUsers(Team team) {
        return getAliveUsers().stream().filter(user -> user.getTeam() != null && user.getTeam().equals(team)).collect(Collectors.toList());
    }

    public List<User> getTeamUsers(Team team) {
        return getAliveUsers().stream().filter(user -> user.getTeam().equals(team)).collect(Collectors.toList());
    }

    @Override
    public int getTotalPlayers() {
        return getUsers().size();
    }

    public boolean hasTeamsWithBed() {
        return getTeamList().stream().anyMatch(Team::hasBed);
    }

    @Override
    public void hideAndShow(Player player) {
//        User user = (User) User.of(player.getUniqueId());
//
//        for (Player target : Bukkit.getOnlinePlayers()) {
//            if (target == null || target.equals(player)) continue;
//
//            player.hidePlayer(target);
//            target.hidePlayer(player);
//        }
//
//        for (Player target : getPlayers()) {
//            if (target == null || target.equals(player)) continue;
//
//            User other = (User) User.of(target.getUniqueId());
//
//            if (!other.hasArena() || !other.getArena().equals(this)) continue;
//
//            // Se o jogador estiver no vanish
//            if (user.isVanish()) {
//                player.showPlayer(target);
//
//                if (other.isVanish())
//                    target.showPlayer(player);
//            }
//
//            if (user.isSpectator() && !other.isVanish()) {
//                player.showPlayer(target);
//
//                if (other.isSpectator())
//                    target.showPlayer(player);
//            }
//
//            if (user.isState(PlayerState.RESPAWNING)) {
//
//                if (other.isState(PlayerState.PLAYING) || other.isState(PlayerState.RESPAWNING))
//                    player.showPlayer(target);
//
//                if (other.isVanish() || other.isSpectator() || other.isState(PlayerState.RESPAWNING))
//                    target.showPlayer(player);
//            }
//
//            if (user.isState(PlayerState.DIED)) {
//
//                if (other.isState(PlayerState.PLAYING) || other.isState(PlayerState.DIED)) {
//                    player.showPlayer(target);
//                }
//
//                if (other.isVanish() || other.isSpectator() || other.isState(PlayerState.DIED)) {
//                    target.showPlayer(player);
//                }
//            }
//
//            if (user.isState(PlayerState.PLAYING)) {
//                if (isState(RoomState.ENDING) && other.isState(PlayerState.PLAYING)) {
//                    player.showPlayer(target);
//                    target.showPlayer(player);
//                }
//
//                if (other.isVanish() || other.isSpectator())
//                    target.showPlayer(player);
//                else if (other.isState(PlayerState.PLAYING)) {
//                    player.showPlayer(target);
//                    target.showPlayer(player);
//                }
//            }
//        }
    }

    public void renderSidebarTeams(User user) {
        Sidebar sidebar = user.getSidebar();

        Team userTeam = user.getTeam();

        for (Team team : getTeamList()) {

            sidebar.addRow(team.getCodeId(), team.getDisplay() + "§f: "
                    + team.getBedName(getAliveUsers(team).size())
                    + (user.isPlayer() && team.equals(userTeam) && !user.isState(PlayerState.DIED)
                    ? " §7(VOCÊ)" : ""));
        }
    }

    public void updateSidebarTeams(User user) {
        Sidebar sidebar = user.getSidebar();

        Team userTeam = user.getTeam();

        for (Team team : getTeamList()) {

            sidebar.updateRow(team.getCodeId(), team.getDisplay() + ": "
                    + team.getBedName(getAliveUsers(team).size())
                    + (user.isPlayer() && team.equals(userTeam) && !user.isState(PlayerState.DIED)
                    ? " §7(VOCÊ)" : ""));
        }
    }

    public void renderSidebarTime(Sidebar sidebar) {
        String prefix = isState(RoomState.STARTING)
                ? "Inicia em §a"
                : isState(RoomState.ENDING)
                ? "§cFim de jogo!"
                : "§7Aguardando...";

        String suffix = isState(RoomState.STARTING)
                ? TimeUtil.formatTime(getTime())
                : "";

        sidebar.addRow("time", prefix + suffix);
        sidebar.blankRow();
    }

    public void updateSidebarTime(Sidebar sidebar) {
        String prefix = isState(RoomState.STARTING)
                ? "Inicia em §a"
                : isState(RoomState.ENDING)
                ? "§cFim de jogo!"
                : "§7Aguardando...";

        String suffix = isState(RoomState.STARTING)
                ? TimeUtil.formatTime(getTime())
                : "";

        sidebar.updateRow("time", prefix + suffix);
        sidebar.updateRow("players", "Players: §a" + getTotalPlayers() + "/" + getMaxPlayers());
    }

    public Top getTop(TopType type) {
        return data.getTop(type);
    }

    public boolean inTop(User user) {
        return data.getTops().stream().anyMatch(top -> top.inTop(user.getAccount().getId()));
    }

    public void verifyTop(TopType type, UUID id, int value) {
        Top top = getTop(type);

        if (top != null)
            top.setTop(id, value);
    }

    public TopUser getTopUser(TopType type, UUID id) {
        Top top = getTop(type);

        if (top == null) {
            Engine.getLogger().warning("O top " + type.name() + " é nulo.");
            return null;
        }

        return top.getUser(id);
    }

    public TopUser getTopUser(TopType type, TopCategory category) {
        Top top = getTop(type);

        if (top == null) {
            Engine.getLogger().warning("O top " + type.name() + " é nulo.");
            return null;
        }

        return top.getUser(category);
    }

    public boolean isFinalKill(User user) {
        Team team = user.getTeam();

        return !team.hasBed() && getAliveUsers(team).size() <= 1;
    }

    /* Lidando com o sistema de geradores */
    public List<OreGenerator> getGenerators() {
        return data.getGenerators();
    }

    public OreGenerator getGenerator(String code) {
        return getGenerators().stream().filter(generator -> generator.getCode().equalsIgnoreCase(code)).findFirst().orElse(null);
    }

    public void spawnGenerators() {
        // Geradores de Diamante / Esmeralda global
        getLocationsByName("ore_generator_" + BedOre.DIAMOND.name().toLowerCase())
                .forEach(signed -> getGenerators().add(new DiamondGenerator(getTotalGenerators(BedOre.DIAMOND) + 1, this)));

        getLocationsByName("ore_generator_" + BedOre.EMERALD.name().toLowerCase())
                .forEach(signed -> getGenerators().add(new EmeraldGenerator(getTotalGenerators(BedOre.EMERALD) + 1, this)));

        // Geradores de Ferro / Ouro para os times
        for (Team team : getTeamList()) {
            if (team == null) continue;

            Forge forge = team.getForge();

            if (forge != null)
                forge.spawn();
        }
    }

    public void checkTeamBeds() {
        for (Team team : getTeamList()) {
            if (team.hasExpired()) {
                team.destructBed();

                Reconnect reconnect = Engine.getReconnectData().of(id(), team.getCodeId());

                if (reconnect != null)
                    Engine.getReconnectData().delete(reconnect.getSender());

                getUsers().forEach(this::updateSidebarTeams);

                send("§cO time " + team.getColoredName() + "§c foi eliminado.");
            }
        }
    }

    public void updateGenerators() {
        // Geradores dos times
        for (Team team : getTeamList()) {
            if (team == null) continue;

            Forge forge = team.getForge();

            for (ForgeGenerator generator : forge.getGenerators().values()) {
                if (generator != null && generator.hasPendentUpdate()) {
                    generator.resetTime();

                    generator.spawn();
                }
            }
        }

        // Geradores globais
        for (OreGenerator generator : getGenerators()) {
            HologramServer hologram = generator.getHologram();

            if (hologram == null) continue;

            int time = generator.getTime();

            updateOreHologram(hologram, generator, time);

            if (time <= 0) {
                generator.spawn();

                generator.setTime(generator.getUpdateTime());

                updateOreHologram(hologram, generator, generator.getTime());
            } else if (!generator.isFull())
                generator.setTime(generator.getTime() - 1);
        }
    }

    protected void updateOreHologram(HologramServer hologram, OreGenerator generator, int time) {
        int lastRow = hologram.getRows().size() - 2;

        hologram.setText(0, "§eNível §c" + generator.getLevel().getTag());
        hologram.setText(lastRow, !generator.isFull()
                ? "§eGera em §c" + (time == 0 ? 1 : time) + "§e segundo" + (time > 1 ? "s" : "")
                : "§cCheio");
    }

    public void upgradeGenerators(BedOre ore, int updateTime) {
        for (OreGenerator generator : getGenerators(ore)) {
            GeneratorLevel next = GeneratorLevel.values()[generator.getLevel().ordinal() + 1];

            generator.setLevel(next);

            generator.setUpdateTime(updateTime);
            generator.setTime(updateTime);
        }
    }

    public GeneratorLevel getGeneratorsLevel(BedOre ore) {
        OreGenerator generator = getGenerators(ore).stream().findFirst().orElse(null);

        return generator != null ? generator.getLevel() : GeneratorLevel.NONE;
    }

    public List<OreGenerator> getGenerators(BedOre ore) {
        return getGenerators().stream().filter(generator -> generator.getOre().equals(ore)).collect(Collectors.toList());
    }

    public OreGenerator getGenerator(BedOre ore, int id) {
        return getGenerators(ore).stream().filter(generator -> generator.getId() == id).findFirst().orElse(null);
    }

    public int getTotalGenerators() {
        return getGenerators().size();
    }

    public int getTotalGenerators(BedOre ore) {
        return getGenerators(ore).size();
    }
}
