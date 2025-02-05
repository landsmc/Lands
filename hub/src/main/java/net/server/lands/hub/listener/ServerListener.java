package net.server.lands.hub.listener;

import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileGroupChangeEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.hub.user.User;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ServerListener implements Listener {

    @EventHandler
    public void onProfileGroupChange(ProfileGroupChangeEvent event) {
        Profile profile = event.getProfile();

        User user = (User) User.of(profile.getId());

        Group group = event.isChange(ProfileGroupChangeMessage.ChangeType.ASSIGNMENT) ? event.getGroup() : profile.getGroup();

        if (user != null && event.isRefresh())
            user.getSidebar().updateRow("rank", "Rank: " + group.getColoredName());
    }

    @EventHandler
    public void onPlayersVisibility(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (event.hasItem() && event.getAction().name().contains("RIGHT")) {

            ItemStack item = event.getItem();

            if (item != null && item.isType(Material.INK_SACK)) {

                user.setVisiblePlayers(!user.isVisiblePlayers());

                if (user.isVisiblePlayers())
                    Bukkit.getOnlinePlayers().forEach(player::showPlayer);
                else
                    Bukkit.getOnlinePlayers().forEach(player::hidePlayer);

                player.setItemInHand(Item.of(Material.INK_SACK, user.isVisiblePlayers() ? 10 : 8,
                        "§fJogadores: " + (user.isVisiblePlayers() ? "§aVisíveis" : "§cInvisíveis")));

                player.updateInventory();
            }
        }
    }
}
