package br.lands.dev.arcade;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandHandler;
import br.lands.dev.engine.bukkit.listener.ListenerHandler;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.BedCollectibleController;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.Material;

import java.util.List;

public class BedWars extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando BedWars...");

        saveDefaultConfig();

        /* Configurações de Servidor */
        ServerOptions.BLOCK_PLACE = true;
        ServerOptions.BLOCK_BREAK = true;

        ServerOptions.DEFAULT_CHAT = false;
        ServerOptions.DAMAGE_ENABLED = true;

        ServerOptions.DROP_ITEM_ENABLED = true;
        ServerOptions.AUTO_CLEAR_DROPS = false;

        ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE = false;

        ServerOptions.BLOCK_INTERACTION_ENABLED = true;
        ServerOptions.NON_INTERACTIVE_BLOCKS = List.of(Material.BED, Material.BED_BLOCK);

        ServerOptions.SPAWN_CREATURES = true;

        Engine.setServerType(ServerType.BEDWARS);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        /* Iniciando jogos */
        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.game.list");

        BedCollectibleController.handle(this);

        /* Iniciando comandos & eventos */
        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade.listener");

        getLogger().info("Bed Wars iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        getManager().getArcade().unload();

        super.onDisable();

        getLogger().info("Bed Wars desligado com sucesso.");
    }
}
