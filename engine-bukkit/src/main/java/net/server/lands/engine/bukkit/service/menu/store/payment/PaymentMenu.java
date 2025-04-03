package net.server.lands.engine.bukkit.service.menu.store.payment;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.pix.objects.coupon.Coupon;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import net.server.lands.engine.api.pix.objects.plan.PixPlan;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class PaymentMenu extends Menu {

    private final PixPlan plan;
    private final OrderProduct product;

    private final Coupon coupon;

    public PaymentMenu(Player player, PixPlan plan, OrderProduct product, Coupon coupon, Menu last) {
        super(player, "Método de pagamento", last, 4);

        this.plan = plan;
        this.product = product;

        this.coupon = coupon;
    }

    @Override
    public void build() {
        clear();

        double subTotal = product.getPrice(),
                discount = coupon != null ? coupon.getDiscount(subTotal) : 0.00,
                total = subTotal - discount;

        add(2, 5, Item.of(Material.SKULL_ITEM, 3, "§aPagar via PIX",
                        "",
                        "§7Produto:",
                        " " + plan.getColor() + Util.color(product.getName()),
                        "",
                        " §7Sub-total: §eR$ " + Util.formatDoubleWithoutRounding(subTotal),
                        " §7Desconto: §c-R$ " + Util.formatDoubleWithoutRounding(discount),
                        " §7Total: §aR$ " + Util.formatDoubleWithoutRounding(total),
                        "",
                        "§eClique para pagar.")
                .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjI4ZjFjMGM1MDkyZTEyZDMzNzcwZGY0NWM1ODQ1YTk2MTA4ODYwMzliMzRhYmU5M2ExNmM1ZTk0MmRmYzhlNCJ9fX0=")
                .click(event -> {
                    sound(MenuSound.SUCCESS);
                    new PaymentGeneratorMenu(getPlayer(), product, total).build();
                }));

        add(getTotalSlots() - 5, product.getIcon().clone()
                .name(plan.getColor() + Util.color(product.getName()))
                .lore("",
                        "§7Total: §aR$ " + Util.formatDoubleWithoutRounding(subTotal)));

        if (isReturnable())
            addBackButton(getTotalSlots() - 6);

        show();
    }
}
