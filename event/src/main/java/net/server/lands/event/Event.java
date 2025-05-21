package net.server.lands.event;

import lombok.Getter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.event.controller.SkitController;
import net.server.lands.event.game.Game;
import net.server.lands.event.variable.Variable;

import java.util.Objects;

public class Event extends BukkitEngine {

    @Getter
    private static Game game;

    @Override
    public void onLoad() {
        super.onLoad();

        Engine.setServerType(ServerType.EVENT);

        ServerOptions.DAMAGE_ENABLED = true;
        ServerOptions.FOOD_ENABLED = Boolean.TRUE.equals(Variable.FOOD.getValueAs(Boolean.class));

        ServerOptions.DROP_ITEM_ENABLED = Boolean.TRUE.equals(Variable.DROPS.getValueAs(Boolean.class));
        ServerOptions.CHAT_ENABLED = true;

        ServerOptions.BLOCK_PLACE = Boolean.TRUE.equals(Variable.BUILD.getValueAs(Boolean.class));
        ServerOptions.BLOCK_BREAK = Boolean.TRUE.equals(Variable.BUILD.getValueAs(Boolean.class));

        ServerOptions.BUCKET_ENABLED = Boolean.TRUE.equals(Variable.BUCKET.getValueAs(Boolean.class));

        ServerOptions.LAVA_DAMAGE = Objects.requireNonNull(Variable.LAVA_DAMAGE.getValueAs(Double.class));

        ServerOptions.BLOCK_PHYSICS = true;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        Server local = Engine.getLocalServer();

        local.writeProperty("enabled", false);

        game = new Game();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".event.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".event.listener");

        getLogger().info("Plugin iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        SkitController.clear();

        super.onDisable();
    }
}
