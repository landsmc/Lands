package net.server.lands.engine.bukkit.service.menu.store.payment;

import lombok.SneakyThrows;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.market.MercadoPagoApi;
import net.server.lands.engine.api.pix.objects.order.PixOrder;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import net.server.lands.engine.api.pix.qrcode.ImageCreator;
import net.server.lands.engine.api.pix.qrcode.PixGenerator;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

public class PaymentGeneratorMenu extends Menu {

    private final OrderProduct product;

    private final double price;

    private final List<Integer> animationSlots = Arrays.asList(3, 4, 5, 14, 23, 22, 21, 12);

    public PaymentGeneratorMenu(Player player, OrderProduct product, double price) {
        super(player, "Gerando pagamento...", 3);

        this.product = product;
        this.price = price;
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

                    Engine.getService().runTask(() -> {
                        close();
                        sound(MenuSound.SUCCESS);

                        generateQr();
                    }, 6L);
                }
            }

        }.runTaskTimer(BukkitEngine.getInstance(), 0L, 6L);
    }

    @SneakyThrows
    protected void generateQr() {
        PixOrder order = Engine.getPixData().createOrder(getPlayer().getUniqueId(), product);

        if (order == null) {
            sound(MenuSound.ERROR);

            getPlayer().sendMessage("§cErro ao tentar gerar a ordem do seu pedido.");
            return;
        }

        boolean automatic = PixCache.isAutomaticEnabled(),
                mapSend = PixCache.isMapSend();

        String payload;

        if (automatic)
            payload = MercadoPagoApi.createPixPayment(getPlayer(), product, price);
        else {
            payload = PixGenerator.generatePayload(PixCache.getKey(), PixCache.getName(), product.getId(), price);

            if (PixCache.isDebug())
                Engine.getLogger().info("[Pix/Market] Payload: " + payload);
        }

        if (payload == null) {
            sound(MenuSound.ERROR);

            getPlayer().sendMessage("§cErro ao tentar gerar o QR Code.");
            return;
        }

        BufferedImage qrCode = (automatic || mapSend) ? ImageCreator.handleQrCode(payload) : null;

        Engine.getLogger().info("[Pix/Market] " + getPlayer().getName() + " gerou um QR Code para " + product.getId());

        ImageCreator.handleMap(getPlayer(), qrCode, product);
    }
}
