package net.server.lands.engine.proxy.listener.list.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.ProxyEngine;
import net.server.lands.engine.proxy.service.config.ConfigHandler;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.StringUtil;

public class ProxyListener implements Listener {

    @EventHandler
    public void onProxyPing(ProxyPingEvent event) {
        ServerPing ping = event.getResponse();

        JsonObject config = ProxyEngine.getInstance().getConfig();

        JsonArray motdList = config.getAsJsonArray(ConfigHandler.MOTD_FOOTERS_KEY);

        String title = "§7...", subTitle = "§7...";

        if (config.has(ConfigHandler.MOTD_HEADER_KEY))
            title = config.get(ConfigHandler.MOTD_HEADER_KEY).getAsString();

        if (motdList != null)
            subTitle = motdList.get(Engine.getRandom().nextInt(motdList.size())).getAsString();

        ping.setDescriptionComponent(new TextComponent(
                StringUtil.StringHelper.makeCenteredMotd(Util.color(title)) + "\n" + StringUtil.StringHelper.makeCenteredMotd("   " + Util.color(subTitle) + "   ")
        ));
    }

    @EventHandler
    public void connect(ServerConnectEvent event) {
        if (event.getReason().equals(ServerConnectEvent.Reason.JOIN_PROXY)) {
            ProxiedPlayer proxied = event.getPlayer();

            Profile account = Engine.getProfileController().of(proxied.getUniqueId());

            if (account == null) {
                event.setCancelled(true);

                proxied.disconnect(TextComponent.fromLegacyText(Constant.PROFILE_LOAD_FAILED_MESSAGE));
                return;
            }

            ServerType category = proxied.getPendingConnection().isOnlineMode() ? ServerType.HUB : ServerType.AUTH;

            Server server = Engine.getServerData().of(category);

            if (server == null || server.getServerInfo() == null) {
                event.setCancelled(true);

                proxied.disconnect(TextComponent.fromLegacyText(String.format(Constant.SERVER_NOT_FOUND_MESSAGE, category.getName())));
                return;
            }

            event.setTarget(server.getServerInfo());
        }
    }
}
