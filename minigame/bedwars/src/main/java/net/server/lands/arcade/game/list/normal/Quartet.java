package net.server.lands.arcade.game.list.normal;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.arena.context.objects.event.Event;
import net.server.lands.arcade.game.arena.context.objects.event.phase.EventPhase;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.TimeUtil;

public class Quartet extends Arcade {

    public Quartet(String mapsDirectory, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_QUARTET, mapsDirectory, minRooms, maxRooms);
    }

    @Override
    public void handleSidebar(User user) {
        Arena arena = user.getArena();

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle((arena.isType(RoomType.CASUAL) ? "§b" : "§5") + "§lBED WARS");

        sidebar.addRow("date", "§7" + DateUtil.getCurrentDate() + " §8" + arena.id());
        sidebar.blankRow();

        // Renderizar scoreboard quando o jogo iniciou
        if (arena.isState(RoomState.PLAYING)) {
            Event event = arena.getEvent();

            if (event != null && event.isNotPhase(EventPhase.SUDDEN_DEATH)) {
                sidebar.addRow("event", event.getPhase().getName() + " em §a" + TimeUtil.time(event.getTime()));

                sidebar.blankRow();
            }

            arena.renderSidebarTeams(user);

            sidebar.blankRow();
            sidebar.addRow("kills", "Kills: §a" + Util.formatNumber(user.getKills()));
            sidebar.addRow("finalKill", "Kills Finais: §a" + Util.formatNumber(user.getFinalKill()));
            sidebar.addRow("bedDestruction", "Camas Destruídas: §a" + Util.formatNumber(user.getBedDestruction()));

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
        TagHandler.updateTag(user.getProfile());
    }

    @Override
    public void updateSidebar(User user) {
        Sidebar sidebar = user.getSidebar();

        sidebar.updateRow("kills", "Kills: §a" + Util.formatNumber(user.getKills()));
        sidebar.updateRow("finalKill", "Kills Finais: §a" + Util.formatNumber(user.getFinalKill()));
        sidebar.updateRow("bedDestruction", "Camas Destruídas: §a" + Util.formatNumber(user.getBedDestruction()));
    }
}
