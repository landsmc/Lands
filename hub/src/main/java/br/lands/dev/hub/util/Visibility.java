package br.lands.dev.hub.util;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.bukkit.api.vanish.VanishHandler;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.user.User;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class Visibility {

    public static void handlePulse(Player player) {
        User user = (User) User.of(player.getUniqueId());
        if (user == null) return;

        Account account = user.getAccount();
        if (account == null) return;

        try {
            for (@NotNull UserModel observerModel : UserModel.getMap().values()) {
                User observer = (User) observerModel;
                Account observerAccount = observer.getAccount();

                if (user.isVisiblePlayers()) {

                    if (VanishHandler.has(observerAccount.player())) {

                        GroupType groupType = observerAccount.getGroupType();

                        if (account.hasGroup(groupType) && account.getToggle().isSeeVanishUsers()) {

                            player.showPlayer(observer.getPlayer());
                        } else {

                            player.hidePlayer(observer.getPlayer());
                        }
                    } else {

                        player.showPlayer(observer.getPlayer());
                    }
                } else {

                    player.hidePlayer(observer.getPlayer());
                }

                if (VanishHandler.has(account.player())) {

                    GroupType rank = account.getGroupType();

                    if (observerAccount.hasGroup(rank) && observerAccount.getToggle().isSeeVanishUsers()) {
                        observer.getPlayer().showPlayer(player);
                    } else {

                        observer.getPlayer().hidePlayer(player);
                    }
                }
            }
        } catch (Exception ignored) {

        }
    }
}
