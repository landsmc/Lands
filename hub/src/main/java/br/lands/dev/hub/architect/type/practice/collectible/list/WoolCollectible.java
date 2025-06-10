package br.lands.dev.hub.architect.type.practice.collectible.list;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.store.payment.objects.category.PaymentCategory;
import br.lands.dev.engine.bukkit.menu.store.StoreMenu;
import br.lands.dev.engine.bukkit.event.list.block.BlockBreakerReturnEvent;
import br.lands.dev.engine.bukkit.util.breaker.BlockBreakerApi;
import br.lands.dev.engine.bukkit.util.breaker.objects.BlockBreak;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.hub.architect.type.practice.collectible.PracticeCollectible;
import br.lands.dev.hub.user.User;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

public class WoolCollectible extends PracticeCollectible implements Listener {

    public WoolCollectible() {
        super("Lã colorida", Item.of(
                Material.WOOL, 2, "§dLã colorida",
                "§7Coloque lãs coloridas no chão.",
                "§7Exclusivo para " + GroupType.AURA.getColoredName() + "§7!",
                "",
                "§eClique para usar."
        ).amount(32));
    }

    @Override
    public boolean has(Player player) {
        User user = (User) User.of(player.getUniqueId());

        return user != null && user.getAccount().hasGroup(GroupType.AURA);
    }

    @EventHandler
    public void onWoolPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        if (isCollectibleItem(event.getItemInHand())) {

            if (!has(player)) {
                event.setCancelled(true);

                new StoreMenu(player, PaymentCategory.normal()).build();
                return;
            }

            event.setCancelled(true);

            Location location = event.getBlockPlaced().getLocation();

            Material material = event.getItemInHand().getType();
            byte data = event.getItemInHand().getData().getData();

            Block block = location.getBlock();

            block.setType(material);
            block.setData(data);

            block.getState().update(true);

            BlockBreakerApi.handleBreakEffect(player.getUniqueId(), event.getBlockPlaced(), 3, true);
        }
    }
}
