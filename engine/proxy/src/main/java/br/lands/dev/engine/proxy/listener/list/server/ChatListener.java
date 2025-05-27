package br.lands.dev.engine.proxy.listener.list.server;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.punishment.Punishment;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.enums.PunishmentReason;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.util.Util;

public class ChatListener implements Listener {

    @EventHandler
    public void onChat(ChatEvent event) {
        ProxiedPlayer player = (ProxiedPlayer) event.getSender();

        Account account = Engine.getProfileController().of(player.getUniqueId());

        if (account == null) return;

        String message = event.getMessage();

        if (!event.isCommand()) {

            // Verificar se está mutado
            if (account.hasPunishment(PunishmentCategory.MUTE)) {
                Punishment punishment = account.getPunishment(PunishmentCategory.MUTE);

                if (!punishment.isReason(PunishmentReason.REPORT)) {
                    account.send("§cVocê está " + (punishment.isTemporary() ? "temporariamente" : "permanentemente") + " mutado nos servidores.");

                    event.setCancelled(true);
                    return;
                }
            }

            // Enviar mensagens no canal de staff
            if (account.isStaffer() && account.getToggle().isStaffChatEnabled()) {
                TagBuilder tag = account.getMainTag();

                Engine.getProfileController()
                        .list(search -> search.isStaffer() && search.getToggle().isStaffChatMessagesEnabled())
                        .forEach(search -> search.send(Constant.STAFF_CHAT_PREFIX + tag.getPrefix() + account.getName() + ": §f" + Util.color(message)));

                event.setCancelled(true);
            }
        }
    }
}
