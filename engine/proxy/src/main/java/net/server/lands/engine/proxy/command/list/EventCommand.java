package net.server.lands.engine.proxy.command.list;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.proxy.command.structure.ProxyCommandContext;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;

public class EventCommand implements CommandInheritor {

    @Command(
            name = "evento",
            aliases = {"event"}
    )
    public void event(ProxyCommandContext context) {
        Profile profile = context.getProfile();

        Server event = Engine.getServerData().of(ServerType.EVENT);

        if (event == null || event.isDead()) {
            profile.send("§cO servidor de eventos está indisponível no momento.");
            return;
        }

        boolean enabled = event.hasProperty("enabled") && (boolean) event.readProperty("enabled");

        String[] args = context.getArgs();

        if (args.length == 0) {

            if (!enabled)
                profile.send("§cNão há eventos disponíveis no momento.");
            else
                profile.redirectTo(ServerType.EVENT);

            return;
        }

        if (!profile.hasGroup(GroupType.PRIME)) {
            profile.send("§cVocê não pode configurar os eventos.");
            return;
        }

        switch (args[0].toLowerCase()) {

            case "abrir" -> {

                if (enabled) {
                    profile.send("§cO servidor de eventos já está ativado.");
                    return;
                }

                Engine.getRedis().publish(RedisChannel.EVENT_OPEN_MESSAGE.getId(), "OPENED");
            }

            case "fechar" -> {

                if (!enabled) {
                    profile.send("§cO servidor de eventos está indisponível.");
                    return;
                }

                Engine.getRedis().publish(RedisChannel.EVENT_CLOSED_MESSAGE.getId(), "CLOSED");
            }

            case "warn" -> {

                if (args.length == 1) {
                    profile.send("§cUso: /" + context.getLabel() + " warn <message>.");
                    return;
                }

                String message = context.getMessage(1, args);

                broadcast(Constant.SERVER_PREFIX + Util.color(message));

                Engine.getRedis().publish(RedisChannel.ARROW_SOUND_GLOBAL.getId(), "ARROW_SOUND_GLOBAL");
            }

            default -> profile.send("§cUso do /" + context.getLabel() + ":",
                    "§c* /" + context.getLabel() + " abrir",
                    "§c* /" + context.getLabel() + " fechar");
        }
    }
}
