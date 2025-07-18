package br.lands.dev.engine.proxy.listener.list.server;

import br.lands.dev.engine.proxy.ProxyEngine;
import br.lands.dev.engine.server.enums.ServerType;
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

        Account account = Engine.getAccountController().of(player.getUniqueId());

        if (account == null) return;

        String message = event.getMessage();

        if (event.isCommand()) {

            boolean ignore = Constant.AUTH_COMMANDS.stream().noneMatch(key -> message.toLowerCase().startsWith(key.toLowerCase()));

            if (ignore && !account.isOriginal() && account.inServer(ServerType.AUTH)) {
                event.setCancelled(true);

                account.send("§cVocê não pode executar comandos sem estar autenticado.");
            }
        } else {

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

                Engine.getAccountController()
                        .list(search -> search.isStaffer() && search.getToggle().isStaffChatMessagesEnabled())
                        .forEach(search -> search.send(Constant.STAFF_CHAT_PREFIX + tag.getPrefix() + account.getName() + ": §f" + Util.color(message)));

                ProxyEngine.getInstance().getDiscord().getWebhookProvider().sendMessage(account, message);
                event.setCancelled(true);
            }
        }
    }
}
