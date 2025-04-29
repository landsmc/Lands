package net.server.lands.arcade;

import net.server.lands.arcade.packet.SoundPacket;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.BedCollectibleController;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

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

        Server local = Engine.getLocalServer();

        local.setWhitelist(true, Set.of(), Set.of());

        /* Iniciando jogos */
        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.game.list");

        BedCollectibleController.handle(this);

        /* Iniciando comandos & eventos */
        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade.listener");

        // Packets
        getManager().getProtocol().addPacketListener(new SoundPacket(this));

        getLogger().info("BedWars iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("BedWars desligado com sucesso.");
    }
}
