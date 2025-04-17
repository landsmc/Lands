package net.server.lands.hub.architect.type.practice.collectible.list;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.store.payment.objects.category.PaymentCategory;
import net.server.lands.engine.bukkit.menu.store.StoreMenu;
import net.server.lands.engine.bukkit.service.event.list.block.BlockBreakerReturnEvent;
import net.server.lands.engine.bukkit.util.breaker.BlockBreakerApi;
import net.server.lands.engine.bukkit.util.breaker.objects.BlockBreak;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.hub.architect.type.practice.collectible.PracticeCollectible;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class WoolCollectible extends PracticeCollectible implements Listener {

    public WoolCollectible() {
        super("Lã tinturada", Item.of(
                Material.WOOL, 2, "§dLã tinturada",
                "§7Coloque lãs pintadas no chão.",
                "§7Exclusivo para " + GroupType.AURA.getColoredName() + "§7!",
                "",
                "§eClique para usar."
        ).amount(64));
    }

    @Override
    public boolean has(Player player) {
        User user = (User) User.of(player.getUniqueId());

        return user != null && user.getProfile().hasGroup(GroupType.AURA);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (isCollectibleItem(event.getItemInHand())) {

            if (!has(player)) {
                event.setCancelled(true);

                new StoreMenu(player, PaymentCategory.normal()).build();
                return;
            }

            event.setCancelled(false);

            BlockBreakerApi.handleBreakEffect(player.getUniqueId(), event.getBlockPlaced(), 3, true);
        }
    }

    @EventHandler
    public void onBlockReturn(BlockBreakerReturnEvent event) {
        BlockBreak blockBreak = event.getBlock();

        if (blockBreak.hasOwner()) {
            Player owner = blockBreak.getOwner();

            if (owner != null && owner.isOnline() && has(owner))
                owner.getInventory().addItem(Item.fromStack(getItem()).clone().amount(1));
        }
    }
}
