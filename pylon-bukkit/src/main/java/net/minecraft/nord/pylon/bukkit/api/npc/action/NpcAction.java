package net.minecraft.nord.pylon.bukkit.api.npc.action;

import org.bukkit.entity.Player;

public interface NpcAction {
    void handleAction(Player player, Action action);
}
