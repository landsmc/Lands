package net.server.lands.arcade.game.arena;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.state.ArenaStateProvider;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.collectible.util.firework.FireworkUtil;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.event.list.arcade.ArcadeArenaEnterEvent;
import net.server.lands.engine.bukkit.user.UserModel;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.Collectors;

public class Arena extends Room {

    public Arena(int id, ArcadeHandler arcade, Map map, Slot slot) {
        super(id, arcade, map, slot);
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
        return getUsers().size() >= getMaxPlayers();
    }

    @Override
    public boolean isFullTeams() {
        return getUsers().size() >= getMaxPlayers();
    }

    @Override
    public void onEnter(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        ArcadeRoute route = user.getRoute();

        Arcade arcade = getArcade();

        Profile profile = user.getProfile();

        getPlayers().add(player);

        if (!user.getArena().equals(this))
            user.setArena(this);

        user.setXpGain(0);
        user.setKills(0);

        user.setTag(!user.isPlayer() ? Tag.SPECTATOR.getBuilder() : Tag.MASKED.getBuilder());

        if (user.isPlayer()) {
            player.teleport(getLocation("spawn"));

            // Definir time se não tiver
            for (TeamPreset team : getTeamsList()) {
                if (team == null || team.isFull()) continue;

                user.setTeam(team);

                team.getMembers().add(player.getUniqueId());
                break;
            }

            send(profile.getTag().getColor() + "§k" + profile.getNickname() + "§e entrou na sala. (§b" + getUsers().size() + "§e/§b" + getMaxPlayers() + "§e)");
        } else if (route.isState(PlayerState.SPECTATOR) || route.isState(PlayerState.VANISH)) {

            user.setState(route.getState());
        }

        hideAndShow(user);

        arcade.handleEnter(player);

        profile.setArcadeRoute(this, user.getState());

        profile.title("");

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
                    user.getMember().updateStats(stats);
                }

                TeamPreset team = user.getTeam();

                if (team != null) {
                    team.getMembers().remove(player.getUniqueId());

                    send(user.getColoredName() + "§e saiu da sala. §7(" + getUsers().size() + "/" + getMaxPlayers() + ")");
                }
            }
        }

        getArcade().handleQuit(player);

        BukkitEngine.getManager().getHologram().removeClients(player);
        BukkitEngine.getManager().getNpc().removeClients(player);
    }

    public void pulse() {
        Arcade arcade = getArcade();

        // Aguardando jogadores, e partir para o Starting...
        if (isState(RoomState.WAITING) && isFullTeams())
            setState(RoomState.STARTING);

        // Iniciando partida
        if (isState(RoomState.STARTING)) {
            // Times cheios, contabilizar...
            if (isFullTeams()) {
                setTime(getTime() - 1);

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

                // Iniciar partida
                if (getTime() <= 0) {
                    setState(RoomState.PLAYING);

                    sound(Sound.LEVEL_UP);
                }
            } else
                // Voltar para Aguardando...
                setState(RoomState.WAITING);
        }

        // Partida em andamento
        if (isState(RoomState.PLAYING)) {
            setTime(getTime() + 1);

            // Lidar com condições da partida
            if (canBeCount()) {
                for (Player player : getPlayers()) {
                    User user = (User) User.of(player.getUniqueId());

                    if (user == null || user.isState(PlayerState.PLAYING)) continue;

                    Profile profile = user.getProfile();

                    int time = user.getRespawn();

                    if (time > 0)
                        user.setRespawn(time - 1);

                    if (time >= 1 && time <= 5) {
                        profile.title("§c§lVOCÊ MORREU!", "§eRenascendo em §c" + time + "§es!");

                        profile.sound(Sound.NOTE_PLING);
                    }

                    if (time == 0) {
                        Location spawn = user.getTeam().getSpawn();

                        if (spawn != null)
                            player.teleport(spawn);

                        profile.sound(Sound.SUCCESSFUL_HIT);

                        user.setState(PlayerState.PLAYING);

                        hideAndShow(user);

                        arcade.handleHotbar(player, this);

                        profile.title("", "§aRenasceu!");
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

            if (getPlayers().isEmpty() || getTime() == 0)
                setState(RoomState.RESET);

            if (hasWinner())
                getWinner().getPlayers().forEach(player -> {
                    if (player != null)
                        FireworkUtil.playFirework(player.getLocation(), FireworkUtil.getRandomEffect());
                });
        }

        updateTimer();
    }

    public void hideAndShow(User user) {
        Player player = user.getPlayer();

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

            if (user.isVanish()) {
                player.showPlayer(target);

                if (other.isVanish())
                    target.showPlayer(player);

                return;
            }

            if (user.isSpectator() && !other.isVanish()) {
                player.showPlayer(target);

                if (other.isSpectator())
                    target.showPlayer(player);

                return;
            }

            if (user.isState(PlayerState.RESPAWNING) || user.isState(PlayerState.DEAD)) {

                // Se não for vanish ou spectator, mostrar o alvo para o player
                if (!(other.isVanish() || other.isSpectator()))
                    player.showPlayer(target);

                // Se o alvo não estiver jogando, mostrar você para ele
                if (!other.isState(PlayerState.PLAYING))
                    target.showPlayer(player);

                return;
            }

            if (user.isState(PlayerState.PLAYING)) {
                if (isState(RoomState.ENDING) && other.isState(PlayerState.PLAYING)) {
                    player.showPlayer(target);
                    target.showPlayer(player);
                }

                if (other.isState(PlayerState.PLAYING)) {
                    if (other.isState(PlayerState.PLAYING) && user.isState(PlayerState.PLAYING)) {
                        player.showPlayer(target);
                        target.showPlayer(player);
                    } else if (!other.isState(PlayerState.PLAYING) && !user.isState(PlayerState.PLAYING)) {
                        player.showPlayer(target);
                        target.showPlayer(player);
                    }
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
        for (Player player : getPlayers()) {
            User user = (User) User.of(player.getUniqueId());

            if (user == null) continue;

            Sidebar sidebar = user.getSidebar();

            sidebar.updateRow("players", "Players: §a" + getUsers().size() + "/" + getMaxPlayers());
            sidebar.updateRow("id", "§7" + DateUtil.getCurrentDate() + " §8" + user.getArena().id());

            String prefix = isState(RoomState.STARTING) ? "Inicia em: " : isState(RoomState.ENDING) ? "Acaba em: "
                    : isState(RoomState.WAITING) ? "§7Aguardando..." : "Tempo: ";

            String suffix = isState(RoomState.WAITING) ? ""
                    : (isState(RoomState.STARTING) || isState(RoomState.ENDING)) ? "§a" + getTime() + "s"
                    : "§7" + getTimeFormat();

            sidebar.updateRow("time", prefix + suffix);
        }
    }

    public List<User> getUsers() {
        return UserModel.getList().stream()
                .map(model -> (User) model)
                .filter(user -> getPlayers().stream().anyMatch(player -> user.getProfile().getId().equals(player.getUniqueId()) && user.isPlayer()))
                .collect(Collectors.toList());
    }

    public List<User> getAliveUsers(TeamPreset team) {
        return getUsers().stream()
                .filter(user -> user.getTeam().equals(team) && user.isState(PlayerState.PLAYING))
                .collect(Collectors.toList());
    }

    public <T extends User> List<T> getUsers(Class<T> userClass) {
        return getUsers().stream()
                .filter(userClass::isInstance)
                .map(userClass::cast)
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

    public TeamPreset getTeamByBed(Location blockLocation) {
        return getTeamsList().stream().filter(team -> team.isYourBed(blockLocation)).findFirst().orElse(null);
    }
}
