package net.server.lands.engine.bukkit.api.vanish;

import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerVanishEnterEvent;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerVanishQuitEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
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

            player.setGameMode(GameMode.CREATIVE);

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

        handle(player);
    }

    public static boolean has(Player player) {
        return vanishList.contains(player);
    }

    public static void remove(Player player) {
        vanishList.remove(player);
    }

    private static void hideOrShow(Player player, boolean show) {
        Profile profile = Engine.getProfileController().of(player.getUniqueId());

        if (!show) {

            GroupType bellowGroup = profile.getGroup().getType().bellow();

            // Esconder o jogador 'player' de todos os que tem um grupo abaixo do dele
            Engine.getProfileController()
                    .list(search -> search.player() != null && !search.hasGroup(bellowGroup))
                    .forEach(search -> search.player().hidePlayer(player));

            profile.send("",
                    "§dVocê entrou no modo vanish.",
                    "§dAgora você está invisível para " + bellowGroup.getColoredName() + "§d e inferiores.",
                    "");
        } else {

            // Mostrar o jogador 'player' para todos os jogadores
            Bukkit.getOnlinePlayers().forEach(target -> target.showPlayer(player));

            profile.send("",
                    "§cVocê saiu do modo vanish.",
                    "§cAgora você está visível para todos.",
                    "");
        }
    }
}
