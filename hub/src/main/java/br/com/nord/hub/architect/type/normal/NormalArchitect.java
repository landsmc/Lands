package br.com.nord.hub.architect.type.normal;

import br.com.nord.hub.architect.Architect;
import br.com.nord.hub.user.User;
import br.com.nord.engine.Constant;
import br.com.nord.engine.Engine;
import br.com.nord.engine.bukkit.api.sidebar.Sidebar;
import br.com.nord.engine.profile.Profile;
import br.com.nord.engine.server.enums.ServerType;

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
    }
}
