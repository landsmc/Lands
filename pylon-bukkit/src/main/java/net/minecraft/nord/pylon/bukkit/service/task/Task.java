package net.minecraft.nord.pylon.bukkit.service.task;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.Plugin;

@Getter
@RequiredArgsConstructor
public abstract class Task implements Runnable {

    private final Plugin plugin;

    public abstract void init();
}