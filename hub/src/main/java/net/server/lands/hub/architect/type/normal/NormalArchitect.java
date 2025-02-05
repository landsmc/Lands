package net.server.lands.hub.architect.type.normal;

import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.enums.ServerType;

public class NormalArchitect extends Architect {

    public NormalArchitect() {
        super(ServerType.HUB);
    }

    @Override
    public void handleSidebar(User user) {
        Profile profile = user.getProfile();

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle(Constant.SERVER_TITLE);
        sidebar.blankRow();

        sidebar.addRow("group", "Rank: " + profile.getGroup().getColoredName());
        sidebar.blankRow();

        sidebar.addRow("lobby_id", "Sala: §7#" + Engine.getServerId());
        sidebar.addRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(profile);
    }
}
