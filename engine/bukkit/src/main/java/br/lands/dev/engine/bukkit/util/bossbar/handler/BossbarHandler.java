package br.lands.dev.engine.bukkit.util.bossbar.handler;

import br.lands.dev.engine.bukkit.util.bossbar.constructor.BossbarConstructor;
import org.bukkit.entity.Player;

public interface BossbarHandler {

    BossbarConstructor getBossbar(Player player);

    boolean hasBossbar(Player player);

    void updateBossbar(Player player);

    void clearBossbar(Player player);
}
