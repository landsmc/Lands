package br.lands.dev.engine.proxy.command.list;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.proxy.command.structure.ProxyCommandContext;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;

public class EventCommand implements CommandInheritor {

    @Command(
            name = "evento",
            aliases = {"event"}
    )
    public void event(ProxyCommandContext context) {
        Account account = context.getAccount();

        Server event = Engine.getServerData().of(ServerType.EVENT);

        if (event == null || event.isDead()) {
            account.send("§cO servidor de eventos está indisponível no momento.");
            return;
        }

        boolean enabled = event.hasProperty("enabled") && (boolean) event.readProperty("enabled");

        String[] args = context.getArgs();

        if (args.length == 0) {

            if (!enabled)
                account.send("§cNão há eventos disponíveis no momento.");
            else
                account.redirectTo(ServerType.EVENT);

            return;
        }

        if (!account.hasGroup(GroupType.PRIME)) {
            account.send("§cVocê não pode configurar os eventos.");
            return;
        }

        switch (args[0].toLowerCase()) {

            case "abrir" -> {

                if (enabled) {
                    account.send("§cO servidor de eventos já está ativado.");
                    return;
                }

                Engine.getRedis().publish(RedisChannel.EVENT_OPEN_MESSAGE.getId(), "OPENED");
            }

            case "fechar" -> {

                if (!enabled) {
                    account.send("§cO servidor de eventos está indisponível.");
                    return;
                }

                Engine.getRedis().publish(RedisChannel.EVENT_CLOSED_MESSAGE.getId(), "CLOSED");
            }

            case "warn" -> {

                if (args.length == 1) {
                    account.send("§cUso: /" + context.getLabel() + " warn <message>.");
                    return;
                }

                String message = context.getMessage(1, args);

                broadcast(Constant.SERVER_PREFIX + Util.color(message));

                Engine.getRedis().publish(RedisChannel.ARROW_SOUND_GLOBAL.getId(), "ARROW_SOUND_GLOBAL");
            }

            default -> account.send("§cUso do /" + context.getLabel() + ":",
                    "§c* /" + context.getLabel() + " abrir",
                    "§c* /" + context.getLabel() + " fechar");
        }
    }
}
