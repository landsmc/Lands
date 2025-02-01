package net.server.lands.engine.proxy.listener.list.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Engine;
import net.server.lands.engine.proxy.ProxyEngine;
import net.server.lands.engine.proxy.service.config.ConfigHandler;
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
}
