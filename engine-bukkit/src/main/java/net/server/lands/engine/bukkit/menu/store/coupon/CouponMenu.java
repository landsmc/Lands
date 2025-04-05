package net.server.lands.engine.bukkit.menu.store.coupon;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.store.payment.PaymentStore;
import net.server.lands.engine.api.store.payment.objects.coupon.PaymentCoupon;
import net.server.lands.engine.api.store.payment.objects.plan.PaymentPlan;
import net.server.lands.engine.api.store.payment.objects.product.PaymentProduct;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.store.payment.PaymentMenu;
import net.server.lands.engine.util.Util;
import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collections;

public class CouponMenu extends Menu {

    private final PaymentPlan plan;
    private final PaymentProduct product;

    public CouponMenu(Player player, PaymentPlan plan, PaymentProduct product, Menu last) {
        super(player, "Código de apoiador", last, 4);

        this.plan = plan;
        this.product = product;
    }

    @Override
    public void build() {
        clear();

        add(2, 4, Item.of(Material.SKULL_ITEM, 3, "§aAplicar código",
                        "§7Receba descontos consideráveis",
                        "§7ao aplicar um código de apoiador.",
                        "",
                        "§eClique para aplicar.")
                .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjliNDNmODEzZGMxZjhjODUzNDU0YzQ1ZjFlZGU5NGY0Mzg3M2RmNDc0MmNkOTBkMThlYzg0MmZhZmI4ODc4ZCJ9fX0=")
                .click(event -> {
                    sound(MenuSound.PAGINATED);

                    new AnvilGUI.Builder()
                            .onClose(snapshot -> build())
                            .itemLeft(Item.of(Material.PAPER))
                            .itemOutput(Item.of(Material.PAPER, "§fInsira o cupom..."))
                            .onClick((slot, snapshot) -> {
                                if (slot != AnvilGUI.Slot.OUTPUT)
                                    return Collections.emptyList();

                                Player player = snapshot.getPlayer();

                                String text = snapshot.getText();

                                PaymentCoupon coupon = PaymentStore.getCoupon(text);

                                if (coupon == null) {
                                    sound(MenuSound.ERROR);

                                    player.sendMessage("§cO código informado não foi encontrado.");

                                    return Collections.singletonList(AnvilGUI.ResponseAction.replaceInputText("Insira o cupom..."));
                                } else {
                                    sound(MenuSound.SUCCESS);

                                    player.sendMessage("§aO código '" + coupon.getName() + "' foi aplicado com sucesso!");

                                    new PaymentMenu(player, plan, product, coupon, this).build();

                                    return Collections.emptyList();
                                }
                            })
                            .text("Insira o cupom...")
                            .plugin(BukkitEngine.getInstance())
                            .open(getPlayer());

                })
        );

        add(2, 6, Item.of(Material.SKULL_ITEM, 3, "§cRecusar código",
                        "§7Não use códigos de apoiadores",
                        "§7para receber desconto.",
                        "",
                        "§eClique para recusar.")
                .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzNhMDNjMDZmZmUyMzU2Y2UwMGFlZjViNzA4ODc4ZDJmZTQzNjVhOTdiYzRkYWUxZTE1NDJjMjdiMmViMzBkZCJ9fX0=")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new PaymentMenu(getPlayer(), plan, product, null, this).build();
                }));

        add(getTotalSlots() - 5, product.getIcon().clone()
                .name(plan.getColor() + Util.color(product.getName()))
                .lore("",
                        "§7Total: §aR$ " + Util.formatDoubleWithoutRounding(product.getPrice())));

        if (isReturnable())
            addBackButton(getTotalSlots() - 6);

        show();
    }
}
