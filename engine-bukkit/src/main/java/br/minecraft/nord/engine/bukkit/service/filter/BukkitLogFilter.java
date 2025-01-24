package br.minecraft.nord.engine.bukkit.service.filter;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.message.Message;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BukkitLogFilter extends AbstractFilter {

    private static final Set<String> DENY_MESSAGES = Stream.of(
            "twice",
            "handleDisconnection",
            "com.mojang.authlib.GameProfile@",
            "lost connection: Disconnected",
            "left the game.",
            "logged in with entity id",
            "UUID of player",
            "Internal Exception",
            "lost connection",
            "has disconnected",
            "reason",
            "disconnected with"
    ).collect(Collectors.toSet());

    public void handle() {
        Logger logger = (Logger) LogManager.getRootLogger();
        logger.addFilter(this);
    }

    @Override
    public Result filter(LogEvent event) {
        return event == null ? Result.NEUTRAL : isLoggable(event.getMessage().getFormattedMessage());
    }

    @Override
    public Result filter(Logger logger, Level level, Marker marker, Message msg, Throwable t) {
        return isLoggable(msg.getFormattedMessage());
    }

    @Override
    public Result filter(Logger logger, Level level, Marker marker, String msg, Object... params) {
        return isLoggable(msg);
    }

    @Override
    public Result filter(Logger logger, Level level, Marker marker, Object msg, Throwable t) {
        return msg == null ? Result.NEUTRAL : isLoggable(msg.toString());
    }

    private Result isLoggable(String msg) {
        if (msg == null) return Result.NEUTRAL;

        if (msg.contains("PACKET")) {
            return Result.NEUTRAL;
        }

        if (msg.contains("issued server command")) {
            String[] split = msg.split("issued server command: /");

            if (split.length == 1) return Result.DENY;

            String name = split[0], command = split[1];

            LogManager.getLogger().info("{}executou: /{}", name, command);
            return Result.DENY;
        }

        for (String deny : DENY_MESSAGES) {
            if (msg.contains(deny)) {
                return Result.DENY;
            }
        }

        return Result.NEUTRAL;
    }
}