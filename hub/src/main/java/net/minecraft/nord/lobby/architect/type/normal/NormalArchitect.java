package net.minecraft.nord.lobby.architect.type.normal;

import net.minecraft.nord.lobby.architect.Architect;
import net.minecraft.nord.lobby.user.User;
import net.minecraft.nord.pylon.Constant;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.bukkit.api.sidebar.Sidebar;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.server.enums.ServerType;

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
