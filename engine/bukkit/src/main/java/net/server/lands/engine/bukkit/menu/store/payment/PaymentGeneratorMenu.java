package net.server.lands.engine.bukkit.menu.store.payment;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.store.payment.Payment;
import net.server.lands.engine.api.store.payment.objects.product.PaymentProduct;
import net.server.lands.engine.backend.database.type.redis.message.list.payment.PaymentGenerateMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.payment.PaymentGeneratedMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;

public class PaymentGeneratorMenu extends Menu {

    private final List<Integer> animationSlots = Arrays.asList(3, 4, 5, 14, 23, 22, 21, 12);

    private final String paymentId;

    public PaymentGeneratorMenu(Player player, PaymentProduct product, double price) {
        super(player, "Gerando pagamento...", 3);

        Payment payment = Payment.builder()
                .payerId(getPlayer().getUniqueId())
                .productId(product.getId())
                .paidValue(price)
                .build();

        this.paymentId = payment.getId();

        new PaymentGenerateMessage(
                payment,
                product.getName()).submit();
    }

    @Override
    public void build() {
        clear();

        startAnimation();

        show();
    }

    private void startAnimation() {
        Item gray = Item.of(Material.STAINED_GLASS_PANE, 7, "§7"),
                green = Item.of(Material.STAINED_GLASS_PANE, 5, "§a");

        // Adicionando todos os vidros
        animationSlots.forEach(slot -> add(slot, gray));

        // Alternar vidro verde nos cinzas
        new BukkitRunnable() {

            int slot = 0;

            @Override
            public void run() {

                if (slot > 0) {
                    int lastSlot = animationSlots.get(slot - 1);

                    set(lastSlot, gray);
                }

                if (slot < animationSlots.size()) {
                    int actualSlot = animationSlots.get(slot);

                    set(actualSlot, green);
                    getPlayer().playSound(Sound.NOTE_PLING, 1, 1);

                    slot++;
                } else {
                    cancel();

                    close();
                    sound(MenuSound.SUCCESS);

                    new PaymentGeneratedMessage(paymentId).submit();
                }
            }

        }.runTaskTimer(BukkitEngine.getInstance(), 0L, 6L);
    }
}
