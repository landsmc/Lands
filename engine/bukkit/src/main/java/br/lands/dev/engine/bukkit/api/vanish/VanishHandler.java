package br.lands.dev.engine.bukkit.api.vanish;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerVanishEnterEvent;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerVanishQuitEvent;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class VanishHandler {

    @Getter
    private static final Set<Player> vanishList = new CopyOnWriteArraySet<>();

    public static void handle(Player player) {
        if (!has(player)) {
            // Entrou

            Bukkit.getScheduler().runTaskLater(BukkitEngine.getInstance(), () -> player.setGameMode(GameMode.CREATIVE), 10L);
            player.setAllowFlight(true);
            player.setFlying(true);

            hideOrShow(player, false);

            vanishList.add(player);

            new PlayerVanishEnterEvent(player).call();
        } else {
            // Saiu

            hideOrShow(player, true);

            player.setGameMode(GameMode.SURVIVAL);

            remove(player);

            new PlayerVanishQuitEvent(player).call();
        }
    }

    public static void force(Player player) {
        vanishList.remove(player);

        player.setGameMode(GameMode.CREATIVE);

        player.setFlying(true);

        vanishList.add(player);

        new PlayerVanishEnterEvent(player).call();
    }

    public static boolean has(Player player) {
        return vanishList.contains(player);
    }

    public static void remove(Player player) {
        vanishList.remove(player);
    }

    private static void hideOrShow(Player player, boolean show) {
        Account account = Engine.getAccountController().of(player.getUniqueId());

        if (!show) {

            GroupType bellowGroup = account.getGroup().getType().bellow();

            // Esconder o jogador 'player' de todos os que tem um grupo abaixo do dele
            Engine.getAccountController()
                    .list(search -> search.player() != null && (!search.hasGroup(bellowGroup) || !search.getToggle().isSeeVanishUsers()))
                    .forEach(search -> search.player().hidePlayer(player));

            account.send("",
                    "§dVocê entrou no modo vanish.",
                    "§dAgora você está invisível para " + bellowGroup.getColoredName() + "§d e inferiores.",
                    "");
        } else {

            // Mostrar o jogador 'player' para todos os jogadores
            Bukkit.getOnlinePlayers().forEach(target -> target.showPlayer(player));

            account.send("",
                    "§cVocê saiu do modo vanish.",
                    "§cAgora você está visível para todos.",
                    "");
        }
    }
}
