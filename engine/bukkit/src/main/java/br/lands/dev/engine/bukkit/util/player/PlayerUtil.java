package br.lands.dev.engine.bukkit.util.player;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criterias;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.List;

public class PlayerUtil {

    public static void refresh(Player player) {
        player.setGameMode(GameMode.ADVENTURE);
        player.getInventory().clear();
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setFireTicks(0);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        player.setExp(0);
        player.setLevel(0);
        player.setFallDistance(0);
    }

    public static void handleLifeBar(List<Player> players) {
        for (Player player : players) {
            Scoreboard scoreboard = player.getScoreboard();

            Objective objective = scoreboard.getObjective("showHealth");

            if (objective == null)
                objective = scoreboard.registerNewObjective("showHealth", Criterias.HEALTH);

            objective.setDisplayName(ChatColor.DARK_RED + "❤");
            objective.setDisplaySlot(DisplaySlot.BELOW_NAME);

            objective.getScore(player.getName()).setScore((int) player.getHealth());
        }
    }

    public static void removeLifeBar(Player player) {
        Scoreboard scoreboard = player.getScoreboard();

        Objective objective = scoreboard.getObjective("showHealth");

        if (objective != null)
            objective.unregister();
    }

}
