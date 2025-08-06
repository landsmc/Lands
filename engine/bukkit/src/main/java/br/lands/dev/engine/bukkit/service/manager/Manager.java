package br.lands.dev.engine.bukkit.service.manager;

import br.lands.dev.engine.bukkit.service.manager.list.*;
import br.lands.dev.engine.bukkit.util.bossbar.controller.BossbarController;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import lombok.Getter;

@Getter
public class Manager {

    private final ArcadeManager arcade = new ArcadeManager();
    private final ArcadeConfigManager arcadeConfig = new ArcadeConfigManager();

    private final MenuManager menu = new MenuManager();
    private final SidebarManager sidebar = new SidebarManager();

    private final NpcManager npc = new NpcManager();
    private final HologramManager hologram = new HologramManager();
    private final CooldownManager cooldown = new CooldownManager();

    private final ProtocolManager protocol = ProtocolLibrary.getProtocolManager();
}
