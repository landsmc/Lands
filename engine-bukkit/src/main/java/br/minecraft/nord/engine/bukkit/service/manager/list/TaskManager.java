package br.minecraft.nord.engine.bukkit.service.manager.list;

import lombok.Getter;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.bukkit.service.task.Task;
import br.minecraft.nord.engine.util.list.loader.ClassLoader;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class TaskManager {

    @Getter
    private static final List<Task> tasks = new ArrayList<>();

    public static void handle(Plugin plugin, String directory) {
        Instant startedAt = Instant.now();

        int loaded = 0;

        Engine.getLogger().info("Registrando tasks...");

        for (Class<?> taskClass : ClassLoader.getClassesForPackage(plugin, directory)) {
            if (Task.class.isAssignableFrom(taskClass)) {
                try {
                    Task task = (Task) taskClass
                            .getConstructor(Plugin.class)
                            .newInstance(plugin);

                    task.init();
                    tasks.add(task);

                    loaded++;
                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "Não foi possível registrar a task " + taskClass.getSimpleName(), e);
                }
            }
        }

        if (loaded > 0)
            Engine.getLogger().info("Registro de tasks concluído com sucesso. (Total de tasks registradas: " + tasks.size()
                    + " em " + Duration.between(startedAt, Instant.now()).toMillis() + "ms)");
    }

    public static void unload() {
        tasks.clear();
        Bukkit.getScheduler().cancelAllTasks();
    }
}
