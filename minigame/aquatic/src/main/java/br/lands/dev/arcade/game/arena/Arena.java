package br.lands.dev.arcade.game.arena;

import br.lands.dev.arcade.Aquatic;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.state.ArenaStateProvider;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.ArcadeHandler;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.api.arcade.objects.room.team.Team;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPreset;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.util.firework.FireworkApi;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import br.lands.dev.engine.bukkit.event.list.arcade.ArcadeArenaEnterEvent;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.bukkit.util.player.PlayerUtil;
import br.lands.dev.engine.member.objects.arcade.stats.ArcadeStats;
import br.lands.dev.engine.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;
import org.github.paperspigot.Title;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class Arena extends Room {
    private int deadline = 4;
    private boolean devMode = false;

    public Arena(int id, ArcadeHandler arcade, Map map, Slot slot) {
        super(id, arcade, map, slot);
        setMinPlayers(getArcade().getArcadeMinPlayers());
        setMaxPlayers(getArcade().getArcadeMaxPlayers());
        setTime(60);
    }

    @Override
    public Arcade getArcade() {
        return (Arcade) super.getArcade();
    }

    @Override
    public void setState(RoomState state) {
        if (isState(state)) return;

        super.setState(state);
        ArenaStateProvider.handle(this, state);
    }

    @Override
    public boolean canBeCount() {
        return getUsers().size() >= getSlot().getMaxPlayers() || isDevMode();
    }

    @Override
    public boolean isFull() {
        return getUsers().size() >= getArcade().getArcadeMaxPlayers();
    }

    @Override
    public boolean isFullTeams() {
        return getUsers().size() >= getArcade().getArcadeMinPlayers();
    }

    public List<Location> getSpawnList() {
        return getTeamsList().stream().map(Team::getSpawn).collect(Collectors.toList());
    }

    @Override
    public void onEnter(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        Arcade arcade = getArcade();

        ArcadeRoute route = user.getRoute();

        Account account = user.getAccount();

        Arena arena = user.getArena();

        if (arena != null && !arena.equals(this)) {
            arena.onQuit(player);

            user.setArena(this);
        }

        getPlayers().add(player);

        user.reset();

        user.setState(VanishHandler.has(player) ? PlayerState.VANISH : route.getState());
        user.setTag(account.getTag());

        player.setHealth(player.getMaxHealth());

        if (player.getFireTicks() > 0)
            Engine.getExecutor().sync(() -> player.setFireTicks(0), 5L);

        player.teleport(getLocation("spawn"));

        if (user.isPlayer()) {
            // Definir time se não tiver
            for (TeamPreset team : getTeamsList()) {
                if (team == null || team.isFull()) continue;

                user.setTeam(team);

                team.getMembers().add(player.getUniqueId());
                break;
            }

            send(account.getColoredName() + "§e entrou na sala. (§b" + getUsers().size() + "§e/§b" + getArcade().getArcadeMaxPlayers() + "§e)");
        } else if (route.isState(PlayerState.SPECTATOR) || route.isState(PlayerState.VANISH)) {

            if (route.isState(PlayerState.VANISH))
                VanishHandler.force(player);
        }

        hideAndShow(player);

        arcade.handleEnter(player);

        account.setArcadeRoute(this, user.getState());

        account.title("");

        BukkitEngine.getManager().getCooldown().resetCooldown(player);

        new ArcadeArenaEnterEvent(this, player, user.getRoute()).call();
    }

    @Override
    public void onQuit(Player player) {
        User user = (User) User.of(player.getUniqueId());

        getPlayers().remove(player);

        if (user != null) {

            if (user.isPlayer()) {

                if (isState(RoomState.PLAYING)) {
                    ArcadeStats stats = user.getMember().getStats(getArcade().getType());

                    stats.addInt(ArcadeNormalStat.DEFEATS, 1);
                    stats.setInt(ArcadeNormalStat.WIN_STREAK, 0);

                    user.getMember().updateStats(stats);
                }

                TeamPreset team = user.getTeam();

                if (team != null) {
                    team.getMembers().remove(player.getUniqueId());

                    send(user.getColoredName() + "§e saiu da sala. §7(" + getUsers().size() + "/" + getArcade().getArcadeMaxPlayers() + ")");
                }
            }
        }

        getArcade().handleQuit(player);

        BukkitEngine.getManager().getHologram().removeClients(player);
        BukkitEngine.getManager().getNpc().removeClients(player);
    }

    @Override
    public void handleTimer() {
        Arcade arcade = getArcade();

        // Aguardando jogadores, e partir para o Starting...
        if (isState(RoomState.WAITING) && isFullTeams())
            setState(RoomState.STARTING);

        // Iniciando partida
        if (isState(RoomState.STARTING)) {
            System.out.println("MIN: " + getMinPlayers() + "/" + getArcade().getArcadeMinPlayers() + " || MAX: " + getMaxPlayers() + "/" + getArcade().getArcadeMaxPlayers());
            System.out.println("> " + getArcade().getClass().getSimpleName());
            // Times cheios, contabilizar...
            if (isFullTeams()) {
                setTime(getTime() - 1);
                if (isFull() && getTime() > 10) {
                    send("§6O tempo foi reduzido para 10 segundos, pois a partida lotou!");
                    setTime(10);
                }

                if (getTime() == 10) {
                    send("§ePrepare-se! A partida inicia em §c" + getTime() + "§e segundos!");
                    sound(Sound.CLICK);

                    title("§c§l" + getTime(), "§ePrepare-se!");
                }

                if (arcade.hasFlag(ArcadeFlag.WITHOUT_MOVING_STARTING)) {

                    if (getTime() <= 3 && getTime() >= 1) {
                        send("§a" + getTime() + "...");
                        title("", "§a" + getTime() + "...");

                        float pitch = getTime() == 3 ? 1f : getTime() == 2 ? 1.2f : 0.9f;

                        sound(Sound.NOTE_PLING, 1, pitch);
                    }

                    if (getTime() == 0) {
                        send("§a§lVAI!");
                        title("", "§a§lVAI!");

                        sound(Sound.LEVEL_UP);
                    }

                } else if (getTime() <= 5 && getTime() >= 1) {
                    send("§eA partida inicia em §c" + getTime() + "§e segundo" + (getTime() > 1 ? "s" : "") + "!");
                    title("", (getTime() > 3 ? "§c" : getTime() > 1 ? "§e" : "§a") + getTime());

                    sound(Sound.NOTE_PLING);
                }

                if (getTime() <= 0) {
                    setState(RoomState.PLAYING);
                    sound(Sound.LEVEL_UP);
                    PlayerUtil.handleLifeBar(new ArrayList<>(getUsers().stream().map(UserModel::getPlayer).toList()));
                }
            } else
                setState(RoomState.WAITING);
        }

        // Partida reiniciando
        if (isState(RoomState.RESTARTING)) {
            if (getTime() > 0)
                setTime(getTime() - 1);
        }

        // Partida em andamento
        if (isState(RoomState.PLAYING)) {
            setTime(getTime() + 1);
            if (getDeadline() <= 4 && getDeadline() > 0) {
                setDeadline(getDeadline() - 1);
                for (Player player : getPlayers()) {
                    if (getDeadline() <= 0) {
                        player.removeMetadata("no_move", Aquatic.getInstance());
                        player.playSound(player.getLocation(), Sound.LEVEL_UP, 1f, 1f);
                    } else {
                        if (!player.hasMetadata("no_move"))
                            player.setMetadata("no_move", new FixedMetadataValue(Aquatic.getInstance(), true));

                        player.sendTitle(new Title("§a§l" + getDeadline(), "", 10, 20, 10));
                    }
                }

                return;
            }

            // Lidar com condições da partida
            if (canBeCount()) {
                for (Player player : getPlayers()) {
                    User user = (User) User.of(player.getUniqueId());

                    if (user == null || user.isState(PlayerState.PLAYING) || user.getState().equals(PlayerState.DIED) || user.isVanish() || user.isSpectator())
                        continue;

                    Account account = user.getAccount();

                    int time = user.getRespawn();

                    if (time > 0)
                        user.setRespawn(time - 1);

                    if (time >= 1 && time <= 5) {
                        account.title("§c§lVOCÊ ESTÁ MORTO!", "§eRenascendo em §c" + time + "§e segundos!");

                        account.sound(Sound.NOTE_PLING);
                    }

                    if (time == 0) {
                        account.sound(Sound.SUCCESSFUL_HIT);

                        user.setState(PlayerState.PLAYING);
                        hideAndShow(player);

                        arcade.spawn(player, this);

                        arcade.handleHotbar(player, this);

                        account.title("", "§aRenasceu!");
                    }
                }
            } else {
                // Encerrar a partida (Jogadores Insuficientes)
                TeamPreset winner = getTeamsList().stream()
                        .filter(team -> !team.isDead())
                        .findFirst()
                        .orElse(null);

                if (winner != null) {
                    setWinner(winner);

                    Engine.getLogger().info("O time '" + winner.getName() + "' venceu a partida de " + getArcade().getName());
                } else
                    send("§4§lAVISO §cNão há jogadores suficientes para continuar!");

                setState(RoomState.ENDING);
            }

            arcade.updateTeamStyleAll(this);
        }

        // Partida encerrando
        if (isState(RoomState.ENDING)) {
            if (getTime() > 0)
                setTime(getTime() - 1);

            if (getPlayers().isEmpty() || getTime() == 0) {
                setState(RoomState.RESET);
                setTime(60);
            }

            if (hasWinner())
                getWinner().getPlayers().forEach(player -> {
                    if (player != null)
                        FireworkApi.random(player.getLocation());
                });
        }

        updateTimer();
    }

    @Override
    public void hideAndShow(Player player) {
        User user = (User) User.of(player.getUniqueId());

        // Primeiro, esconda todos os jogadores
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target == null || target.equals(player)) continue;

            player.hidePlayer(target);
            target.hidePlayer(player);
        }

        // Agora, aplique a lógica personalizada para mostrar os jogadores corretamente
        for (Player target : getPlayers()) {
            if (target == null || target.equals(player)) continue;

            User other = (User) User.of(target.getUniqueId());

            // Se o jogador estiver no vanish
            if (user.isVanish()) {
                player.showPlayer(target);

                if (other.isVanish())
                    target.showPlayer(player);
            }

            if (user.isSpectator() && !other.isVanish()) {
                player.showPlayer(target);

                if (other.isSpectator())
                    target.showPlayer(player);
            }

            if (user.isState(PlayerState.RESPAWNING)) {

                if (other.isState(PlayerState.PLAYING) || other.isState(PlayerState.RESPAWNING))
                    player.showPlayer(target);

                if (other.isVanish() || other.isSpectator() || other.isState(PlayerState.RESPAWNING))
                    target.showPlayer(player);
            }

            if (user.isState(PlayerState.DIED)) {

                if (other.isState(PlayerState.PLAYING) || other.isState(PlayerState.DIED))
                    player.showPlayer(target);

                if (other.isVanish() || other.isSpectator() || other.isState(PlayerState.DIED))
                    target.showPlayer(player);
            }

            if (user.isState(PlayerState.PLAYING)) {
                if (isState(RoomState.ENDING) && other.isState(PlayerState.PLAYING)) {
                    player.showPlayer(target);
                    target.showPlayer(player);
                }

                if (other.isVanish() || other.isSpectator())
                    target.showPlayer(player);
                else if (other.isState(PlayerState.PLAYING)) {
                    player.showPlayer(target);
                    target.showPlayer(player);
                }
            }
        }
    }

    public List<TeamPreset> getTeamsList() {
        return getTeams().stream()
                .map(team -> (TeamPreset) team)
                .collect(Collectors.toList());
    }

    public void handleTimer(Sidebar sidebar) {
        String prefix = isState(RoomState.STARTING) ? "Inicia em: " : isState(RoomState.ENDING) ? "Acaba em: "
                : isState(RoomState.WAITING) ? "§7Aguardando..." : "Tempo: ";

        String suffix = isState(RoomState.WAITING) ? ""
                : (isState(RoomState.STARTING) || isState(RoomState.ENDING)) ? "§a" + getTime() + "s"
                : "§7" + getTimeFormat();

        sidebar.addRow("time", prefix + suffix);
    }

    public void updateTimer() {
        String prefix = isState(RoomState.STARTING) ? "Inicia em: " : isState(RoomState.ENDING) ? "Acaba em: "
                : isState(RoomState.WAITING) ? "§7Aguardando..." : "Tempo: ";

        String suffix = isState(RoomState.WAITING) ? ""
                : (isState(RoomState.STARTING) || isState(RoomState.ENDING)) ? "§a" + getTime() + "s"
                : "§7" + getTimeFormat();

        for (Player player : getPlayers()) {
            User user = (User) User.of(player.getUniqueId());

            if (user == null) continue;

            Sidebar sidebar = user.getSidebar();

            sidebar.updateRow("players", "Players: §a" + getUsers().size() + "/" + getMaxPlayers());
            sidebar.updateRow("id", "§8" + user.getArena().id());

            sidebar.updateRow("time", prefix + suffix);
        }
    }

    public List<User> getUsers() {
        return UserModel.getList().stream()
                .map(model -> (User) model)
                .filter(user -> user != null && getPlayers().stream().anyMatch(player -> user.getAccount().getId().equals(player.getUniqueId()) && user.isPlayer()))
                .collect(Collectors.toList());
    }

    public User getFirstUser(TeamPreset team) {
        return getUsers().stream().filter(user -> user.hasTeam() && user.getTeam().equals(team)).findFirst().orElse(null);
    }

    public List<TeamPreset> getAliveTeams() {
        return getTeamsList().stream()
                .filter(team -> {
                    List<User> users = getAliveUsers(team);

                    return !team.isDead() && !users.isEmpty();
                })
                .collect(Collectors.toList());
    }

    public List<User> getAliveUsers() {
        return getUsers().stream()
                .filter(user -> user.hasTeam() && (user.isState(PlayerState.PLAYING) || user.isState(PlayerState.RESPAWNING)))
                .collect(Collectors.toList());
    }

    public List<User> getAliveUsers(TeamPreset team) {
        return getUsers().stream()
                .filter(user -> user.getTeam().equals(team) && (user.isState(PlayerState.PLAYING) || user.isState(PlayerState.RESPAWNING)))
                .collect(Collectors.toList());
    }

    public boolean isReady(Player player) {
        User user = (User) User.of(player.getUniqueId());

        return isState(RoomState.PLAYING) && user != null && user.isPlayer();
    }

    public void pullBack(Player player) {
        Vector pushDirection = player.getLocation().getDirection().setY(0).normalize().multiply(-0.7);
        pushDirection.setY(0.6);

        player.setVelocity(pushDirection);
    }
}
