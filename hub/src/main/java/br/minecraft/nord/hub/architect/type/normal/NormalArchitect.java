package br.minecraft.nord.hub.architect.type.normal;

import br.minecraft.nord.hub.architect.Architect;
import br.minecraft.nord.hub.user.User;
import br.minecraft.nord.pylon.Constant;
import br.minecraft.nord.pylon.Pylon;
import br.minecraft.nord.pylon.bukkit.api.sidebar.Sidebar;
import br.minecraft.nord.pylon.profile.Profile;
import br.minecraft.nord.pylon.server.enums.ServerType;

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

        sidebar.addRow("lobby_id", "Sala: §7#" + Pylon.getServerId());
        sidebar.addRow("players", "Players: §a" + Pylon.getServerData().getOnlinePlayers());

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
    }
}
