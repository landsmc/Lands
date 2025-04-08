package net.server.lands.engine.bukkit.menu.store;

import lombok.Setter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.store.payment.Payment;
import net.server.lands.engine.api.store.payment.PaymentStore;
import net.server.lands.engine.api.store.payment.objects.category.PaymentCategory;
import net.server.lands.engine.api.store.payment.objects.plan.PaymentPlan;
import net.server.lands.engine.api.store.payment.objects.product.PaymentProduct;
import net.server.lands.engine.api.store.payment.objects.state.PaymentState;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.store.coupon.CouponMenu;
import net.server.lands.engine.bukkit.util.protocol.ProtocolHandler;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.List;

@Setter
public class StoreMenu extends Menu {

    private PaymentCategory category;
    private PaymentPlan plan;

    private boolean showRequests = false;

    public StoreMenu(Player player, PaymentCategory category) {
        super(player, "Seu Manoel: " + category.getName(), 6, 21);
        this.category = category;
    }

    @Override
    public void build() {
        clear();

        updateMenuTitle();

        handleCategories();
        handleProducts();

        show();
    }

    private void updateMenuTitle() {

        String title = "Seu Manoel: " + category.getName();
        if (plan != null) {
            title += ", " + plan.getName();
        }

        setTitle(title);
        updateTitle();
    }

    private void handleCategories() {
        int slot = 1;
        int selectedSlot = -1;

        for (PaymentCategory category : PaymentStore.getCategories()) {

            boolean selected = isCategory(category) && !showRequests;

            if (selected) selectedSlot = slot;

            Item icon = category.getIcon().clone()
                    .name("§a" + category.getName())
                    .flags(ItemFlag.values())
                    .lore("", selected ? "§cVisualizando." : "§eClique para ver.")
                    .click(event -> {

                        if (selected && plan == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        setCategory(category);
                        setPlan(null);

                        sound(MenuSound.SUCCESS);
                        build();
                    });

            if (selected) {
                icon.unsafeEnchantment(Enchantment.DURABILITY, 1);
            }

            add(slot++, icon);
        }

        add(1, 8, Item.of(Material.BOOK, "§aMeus pedidos", "", "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);

                    setShowRequests(true);
                    build();
                }));

        for (int glassSlot = 9; glassSlot < 18; glassSlot++) {
            boolean glow = (selectedSlot + 9) == glassSlot && !showRequests
                    || showRequests && glassSlot == 16;

            add(glassSlot, Item.of(Material.STAINED_GLASS_PANE, glow ? 5 : 7,
                    "§8↑ Categorias", "§8↓ Produtos"));
        }
    }

    private void handleProducts() {
        if (showRequests) {

            List<Payment> orders = Engine.getPaymentData().getPaymentByPayer(getPlayer().getUniqueId());

            if (orders.isEmpty())
                addErrorButton(31, "§cNão há pedidos.");
            else {

                page(orders, 19, (payment, slot) -> {

                    ChatColor color = payment.isState(PaymentState.APPROVED) ? ChatColor.GREEN
                            : payment.isState(PaymentState.PENDING) ? ChatColor.YELLOW
                            : ChatColor.RED;

                    PaymentProduct product = payment.getProduct();

                    List<String> lore = List.of(
                            "",
                            "§7Estado: " + color + payment.getState().getName(),
                            "",
                            "§7Valor total: §aR$" + Util.formatNumberWithComma(payment.getPaidValue()),
                            "§7Data: §a" + DateUtil.getSimpleDate(payment.getCreatedAt()),
                            "",
                            "§7Produto:",
                            " §b" + product.getName()
                    );

                    add(slot, Item.of(Material.WOOL, ColorUtil.getIdByColor(color), color + "Pedido #" + payment.getId(), lore));

                });
            }

        } else {
            List<PaymentPlan> plans = PaymentStore.getPlans(category);

            switch (category.getId().toLowerCase()) {
                case "rank" -> handleRankProducts(plans);
                case "tag" -> addErrorButton(31, "§cNão há produtos.");
            }
        }
    }

    private void handleRankProducts(List<PaymentPlan> plans) {
        if (plan == null) {
            int column = 4;

            for (PaymentPlan plan : plans) {
                List<String> lore = new ArrayList<>();

                lore.add("§8Planos");
                lore.add("");
                lore.addAll(handleBenefitsLore(plan));
                lore.add("");
                lore.add("§eClique para visitar.");

                add(4, column, plan.getIcon().clone()
                        .name(plan.getColoredName())
                        .lore(lore)
                        .click(event -> {
                            setPlan(plan);
                            sound(MenuSound.SUCCESS);
                            build();
                        }));

                add(5, column, Item.of(Material.PAPER,
                                plan.getColor() + "Benefícios do " + plan.getName(), "",
                                "§eClique para saber mais.")
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            ProtocolHandler.openBook(getPlayer(), plan.getBook());
                        }));

                column += 2;
            }
        } else {
            int column = 3;
            for (PaymentProduct product : plan.getProducts()) {
                boolean isBought = Engine.getPaymentData()
                        .isBoughtProduct(getPlayer().getUniqueId(), product.getId());

                List<String> lore = new ArrayList<>();

                lore.add("§8" + product.getDescription());
                lore.add("");
                lore.addAll(handleBenefitsLore(plan));
                lore.add("");
                lore.add("§7Preço: §aR$ " + Util.formatDoubleWithoutRounding(product.getPrice()));
                lore.add("");
                lore.add(isBought ? "§cProduto adquirido." : "§eClique para comprar.");

                add(4, column, product.getIcon().clone()
                        .name(plan.getColor() + Util.color(product.getName()))
                        .lore(lore)
                        .click(event -> {
                            if (isBought) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            sound(MenuSound.PAGINATED);
                            new CouponMenu(getPlayer(), plan, product, this).build();
                        }));

                column += 2;
            }
        }
    }

    private List<String> handleBenefitsLore(PaymentPlan plan) {
        List<String> lore = new ArrayList<>();
        List<String> benefits = plan.getBenefits();

        for (int i = 0; i < Math.min(benefits.size(), 4); i++) {
            lore.add("§a" + Constant.CHECK_SYMBOL + " §7" + Util.color(benefits.get(i)));
        }

        return lore;
    }

    private boolean isCategory(PaymentCategory category) {
        return this.category.getId().equalsIgnoreCase(category.getId());
    }
}