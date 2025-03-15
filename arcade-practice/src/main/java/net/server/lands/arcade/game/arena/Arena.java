package net.server.lands.arcade.game.arena;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.event.list.arcade.ArcadeArenaEnterEvent;
import net.server.lands.engine.bukkit.user.UserModel;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.entity.Player;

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
    public void onEnter(Player player) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) {
            player.kickPlayer(Constant.PROFILE_LOAD_FAILED_MESSAGE);
            return;
        }

        Arcade arcade = getArcade();

        Profile profile = user.getProfile();

        getPlayers().add(player);

        if (!user.getArena().equals(this))
            user.setArena(this);

        arcade.handleEnter(player);

        profile.setArcadeRoute(this, user.getState());

        profile.title("");

        new ArcadeArenaEnterEvent(this, player, user.getRoute()).call();
    }

    @Override
    public void onQuit(Player player) {
        BukkitEngine.getManager().getHologram().removeClients(player);
        BukkitEngine.getManager().getNpc().removeClients(player);

        getPlayers().remove(player);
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

            sidebar.updateRow("players", "Players: §a" + getMatchUsers().size() + "/" + getMaxPlayers());
            sidebar.updateRow("id", "§7" + DateUtil.getCurrentDate() + " §8" + user.getArena().id());

            String prefix = isState(RoomState.STARTING) ? "Inicia em: " : isState(RoomState.ENDING) ? "Acaba em: "
                    : isState(RoomState.WAITING) ? "§7Aguardando..." : "Tempo: ";

            String suffix = isState(RoomState.WAITING) ? ""
                    : (isState(RoomState.STARTING) || isState(RoomState.ENDING)) ? "§a" + getTime() + "s"
                    : "§7" + getTimeFormat();

            sidebar.updateRow("time", prefix + suffix);
        }
    }

    public List<User> getMatchUsers() {
        return UserModel.getList().stream()
                .map(model -> (User) model)
                .filter(user -> getPlayers().stream().anyMatch(player -> user.getProfile().getId().equals(player.getUniqueId()) && user.isPlayer()))
                .collect(Collectors.toList());
    }

}
