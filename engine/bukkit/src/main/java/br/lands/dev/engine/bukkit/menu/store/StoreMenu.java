package br.lands.dev.engine.bukkit.menu.store;

import lombok.Setter;
import net.md_5.bungee.api.ChatColor;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.store.payment.Payment;
import br.lands.dev.engine.api.store.payment.PaymentStore;
import br.lands.dev.engine.api.store.payment.objects.category.PaymentCategory;
import br.lands.dev.engine.api.store.payment.objects.plan.PaymentPlan;
import br.lands.dev.engine.api.store.payment.objects.product.PaymentProduct;
import br.lands.dev.engine.api.store.payment.objects.state.PaymentState;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.menu.store.coupon.CouponMenu;
import br.lands.dev.engine.bukkit.util.protocol.ProtocolHandler;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.DateUtil;
import br.lands.dev.engine.util.list.bukkit.ColorUtil;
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

        String header = "Seu Manoel: ";

        String title = header + category.getName();

        if (showRequests)
            title = header + "Pedidos";
        else if (plan != null)
            title += ", " + plan.getName();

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
                    .lore(!selected ? "§eClique para ver." : "§cVisualizando.")
                    .click(event -> {

                        if (selected && plan == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        setCategory(category);
                        setPlan(null);

                        setPageNumber(1);
                        setTotalPages(1);

                        setInitialTitle("Seu Manoel: " + category.getName());

                        setShowRequests(false);

                        sound(MenuSound.SUCCESS);
                        build();
                    });

            if (selected) {
                icon.unsafeEnchantment(Enchantment.DURABILITY, 1);
            }

            add(slot++, icon);
        }

        add(1, 8, Item.of(Material.BOOK, "§aMeus pedidos",
                        !showRequests ? "§eClique para ver." : "§cVisualizando.")
                .click(event -> {
                    setShowRequests(true);

                    sound(MenuSound.SUCCESS);
                    build();
                }));

        for (int glassSlot = 9; glassSlot < 18; glassSlot++) {
            boolean glow = (selectedSlot + 9) == glassSlot
                    && !showRequests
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

                setMaxItems(21);

                page(orders, 19, (payment, slot) -> {

                    ChatColor color = payment.isState(PaymentState.APPROVED) ? ChatColor.GREEN
                            : payment.isState(PaymentState.PENDING) ? ChatColor.YELLOW
                            : ChatColor.RED;

                    PaymentProduct product = payment.getProduct();

                    List<String> lore = List.of(
                            "",
                            "§7Condição: " + color + payment.getState().getName(),
                            "",
                            "§7Valor total: §aR$" + Util.formatNumberWithComma(payment.getPaidValue()),
                            "§7Data: §a" + DateUtil.getSimpleDate(payment.getCreatedAt()),
                            "",
                            "§7Produto:",
                            " " + product.getColor() + product.getName()
                    );

                    add(slot, Item.of(Material.WOOL, ColorUtil.getIdByColor(color), color + "Pedido #" + payment.getId(), lore));
                });
            }

            return;
        }

        if (plan != null) {
            handlePlanProducts(plan.getProducts());
        } else {
            List<PaymentPlan> plans = PaymentStore.getPlans(category);
            this.handleProducts(plans);
        }
    }

    private void handlePlanProducts(List<PaymentProduct> products) {
        if (products.isEmpty()) {
            addErrorButton(31, "§cNão há produtos.");
            return;
        }

        int firstSlot = 4 * 9 + 3;

        setMaxItems(21);

        page(products, getTotalSlots() - 6, getTotalSlots() - 4, firstSlot, (product, slot) -> {
            int offset = slot - firstSlot;

            int col = 3 + (offset * 2);
            int row = 4;

            add(row, col, buildProduct(plan, product));
        });
    }

    private void handleProducts(List<PaymentPlan> plans) {

        if (plans.isEmpty()) {
            addErrorButton(31, "§cNão há produtos.");
            return;
        }

        List<Object> items = new ArrayList<>();

        for (PaymentPlan p : plans) {
            if (!p.isUnique() || p.getProducts().size() == 1)
                items.add(p);
        }

        // produtos de plano(s) unique com vários produtos
        for (PaymentPlan p : plans) {
            if (p.isUnique() && p.getProducts().size() > 1)
                items.addAll(p.getProducts());
        }

        int firstSlot = 4 * 9 + 3;

        setMaxItems(3);

        page(items, getTotalSlots() - 6, getTotalSlots() - 4, firstSlot, (obj, slot) -> {
            int offset = slot - firstSlot;

            int col = 3 + (offset * 2);
            int row = 4;

            if (obj instanceof PaymentPlan) {
                PaymentPlan plan = (PaymentPlan) obj;

                boolean unique = plan.isUnique();

                add(row, col, !unique
                        ? buildPlan(plan)
                        : buildProduct(plan, plan.getProducts().get(0)));

                add(5, col, Item.of(Material.PAPER,
                                plan.getColor() + "Benefícios do " + plan.getName(),
                                "§eClique para saber mais.")
                        .click(e -> {
                            sound(MenuSound.PAGINATED);
                            ProtocolHandler.openBook(getPlayer(), plan.getBook());
                        }));
            } else {
                PaymentProduct prod = (PaymentProduct) obj;
                PaymentPlan plan = prod.getPlan();

                add(row, col, buildProduct(plan, prod));
            }
        });
    }

    private Item buildPlan(PaymentPlan plan) {
        List<String> lore = new ArrayList<>();

        lore.add("§8Planos");
        lore.add("");
        lore.addAll(handleBenefitsLore(plan));
        lore.add("");
        lore.add("§eClique para visitar.");

        return plan.getIcon().clone()
                .name(plan.getColoredName())
                .lore(lore)
                .flags(ItemFlag.values())
                .click(event -> {
                    setPlan(plan);
                    sound(MenuSound.SUCCESS);
                    build();
                });
    }

    private Item buildProduct(PaymentPlan plan, PaymentProduct product) {
        boolean isBought = Engine.getPaymentData()
                .isBoughtProduct(getPlayer().getUniqueId(), product.getId());

        List<String> lore = new ArrayList<>();

        lore.add("§8" + product.getDescription());
        lore.add("");

        if (!product.getLore().isEmpty()) {
            lore.addAll(product.getLore().stream().map(benefit -> "§7" + benefit).toList());
            lore.add("");
        }

        List<String> benefits = new ArrayList<>(product.getBenefits());

        if (!benefits.isEmpty()) {
            benefits = benefits.stream()
                    .map(benefit -> "§a" + Constant.CHECK_SYMBOL + " §7" + benefit)
                    .toList();

            lore.addAll(benefits);
        } else
            lore.addAll(handleBenefitsLore(plan));

        lore.add("");
        lore.add("§7Preço: §aR$ " + Util.formatDoubleWithoutRounding(product.getPrice()));
        lore.add("");
        lore.add(isBought ? "§cProduto adquirido." : "§eClique para comprar.");

        Item icon = product.getIcon().clone();

        return icon
                .name(product.getColor() + Util.color(product.getName()))
                .lore(lore)
                .flags(ItemFlag.values())
                .click(event -> {
                    if (isBought) {
                        sound(MenuSound.ERROR);
                        return;
                    }

                    sound(MenuSound.PAGINATED);
                    new CouponMenu(getPlayer(), plan, product, this).build();
                });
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