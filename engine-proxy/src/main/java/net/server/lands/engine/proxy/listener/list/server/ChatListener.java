package net.server.lands.engine.proxy.listener.list.server;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.punishment.Punishment;
import net.server.lands.engine.api.punishment.enums.PunishmentCategory;
import net.server.lands.engine.api.punishment.enums.PunishmentReason;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.util.Util;

public class ChatListener implements Listener {

    @EventHandler
    public void onChat(ChatEvent event) {
        ProxiedPlayer player = (ProxiedPlayer) event.getSender();

        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (profile == null) return;

        String message = event.getMessage();

        if (!event.isCommand()) {

            // Verificar se está mutado
            if (profile.hasPunishment(PunishmentCategory.MUTE)) {
                Punishment punishment = profile.getPunishment(PunishmentCategory.MUTE);

                if (!punishment.isReason(PunishmentReason.REPORT)) {
                    profile.send("§cVocê está " + (punishment.isTemporary() ? "temporariamente" : "permanentemente") + " mutado nos servidores.");

                    event.setCancelled(true);
                    return;
                }
            }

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
