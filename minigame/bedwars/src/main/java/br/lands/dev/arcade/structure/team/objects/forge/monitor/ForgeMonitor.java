package br.lands.dev.arcade.structure.team.objects.forge.monitor;

import br.lands.dev.arcade.BedWars;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.structure.team.objects.forge.Forge;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import org.bukkit.scheduler.BukkitRunnable;

public class ForgeMonitor {
    
    private static final long CHECK_INTERVAL = 20L * 10; // 10 segundos
    private static final long STUCK_THRESHOLD = 30000L; // 30 segundos
    
    public static void startMonitoring(Arena arena) {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Se a arena não estiver mais ativa, cancelar o monitor
                if (arena == null || !arena.isState(RoomState.PLAYING)) {
                    cancel();
                    return;
                }
                
                try {
                    checkAllForges(arena);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.runTaskTimer(BedWars.getInstance(), CHECK_INTERVAL, CHECK_INTERVAL);
    }
    
    private static void checkAllForges(Arena arena) {
        long currentTime = System.currentTimeMillis();
        
        for (Team team : arena.getTeamList()) {
            if (team == null || team.getForge() == null) continue;
            
            Forge forge = team.getForge();
            
            for (ForgeGenerator generator : forge.getGenerators().values()) {
                if (generator == null) continue;
                
                // Verificar se o gerador está "preso"
                if (isGeneratorStuck(generator, currentTime)) {
                    // Log para debug
                    System.out.println("[ForgeMonitor] Corrigindo gerador preso: " + generator.getIdentifier());
                    
                    // Forçar reset do gerador
                    generator.forceReset();
                }
                
                // Verificar se o gerador deveria ter atualizado
                if (generator.hasPendentUpdate()) {
                    try {
                        generator.spawn();
                        generator.resetTime();
                    } catch (Exception e) {
                        System.out.println("[ForgeMonitor] Erro ao executar spawn do gerador: " + generator.getIdentifier());
                        e.printStackTrace();
                        generator.forceReset();
                    }
                }
            }
        }
    }
    
    private static boolean isGeneratorStuck(ForgeGenerator generator, long currentTime) {
        if (!generator.isDone()) {
            long timeSinceUpdate = currentTime - generator.getUpdateAt();
            return timeSinceUpdate > STUCK_THRESHOLD;
        }
        
        if (generator.getUpdateAt() > 0 && generator.getUpdateAt() < (currentTime - STUCK_THRESHOLD)) {
            return true;
        }
        
        return false;
    }
}