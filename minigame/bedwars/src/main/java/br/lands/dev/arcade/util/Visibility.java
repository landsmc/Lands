package br.lands.dev.arcade.util;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Visibility {

    public static void refresh(Player player) {
        User user = (User) User.of(player.getUniqueId());
        Arena arena = user.getArena();
        if (arena == null) {
            hideAll(player);
            return;
        }

        boolean shouldHide = user.isSpectator();
        for (Player other : Bukkit.getOnlinePlayers()) {
            User observerUser = (User) User.of(other.getUniqueId());
            Account observerAccount = observerUser.getAccount();
            if (observerUser.getState().equals(PlayerState.RESPAWNING)) {
                player.hidePlayer(other);
                continue;
            }

            if (VanishHandler.has(observerAccount.player())) {
//                RankCategory rank = Vanish.getInstance().getRank(other.getUniqueId());
                if (user.getAccount().hasGroup(observerAccount.getGroupType()))
                    player.showPlayer(other);
                else
                    player.hidePlayer(other);
            } else {
                if (!other.getWorld().getUID().equals(player.getWorld().getUID())) {
                    player.hidePlayer(other);
                    other.hidePlayer(player);
                } else {
                    User otherUser = (User) User.of(other.getUniqueId());
                    if (shouldHide)
                        other.hidePlayer(player);

                    if (otherUser.isSpectator()) {
                        player.hidePlayer(other);
                        continue;
                    }

                    player.showPlayer(other);
                    if (!shouldHide)
                        other.showPlayer(player);
                }
            }
        }
    }

    public static void refreshWorld(Player player) {
        User user = (User) User.of(player.getUniqueId());
        Arena room = user.getArena();
        if (room == null) {
            hideAll(player);
            return;
        }

        boolean shouldHide = user.isSpectator();
        for (Player other : player.getWorld().getPlayers()) {
            User otherUser = (User) User.of(other.getUniqueId());
            if (shouldHide)
                other.hidePlayer(player);

            if (otherUser.isSpectator()) {
                player.hidePlayer(other);
                continue;
            }

            player.showPlayer(other);
            if (!shouldHide) {
                other.showPlayer(player);
            }
        }
    }

    public static void hideAll(Player player) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            other.hidePlayer(player);
            player.hidePlayer(other);
        }
    }
}
