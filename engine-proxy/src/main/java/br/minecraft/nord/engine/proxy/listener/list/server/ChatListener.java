package br.minecraft.nord.engine.proxy.listener.list.server;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.profile.metadata.tag.builder.TagBuilder;
import br.minecraft.nord.engine.util.Util;

public class ChatListener implements Listener {

    @EventHandler
    public void onChat(ChatEvent event) {
        ProxiedPlayer player = (ProxiedPlayer) event.getSender();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile == null) return;

        String message = event.getMessage();

        if (!event.isCommand()) {

            // Enviar mensagens no canal de staff
            if (profile.isStaffer() && profile.getToggle().isStaffChatEnabled()) {
                TagBuilder tag = profile.getMainTag();

                Engine.getProfileController()
                        .list(search -> search.isStaffer() && search.getToggle().isStaffChatMessagesEnabled())
                        .forEach(search -> search.send(Constant.STAFF_CHAT_PREFIX + tag.getPrefix() + profile.getName() + ": §f" + Util.color(message)));

                event.setCancelled(true);
            }
        }
    }
}
