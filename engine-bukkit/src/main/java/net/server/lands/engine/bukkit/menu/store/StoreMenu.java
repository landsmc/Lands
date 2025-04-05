package net.server.lands.engine.bukkit.menu.store;

import lombok.Setter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.store.payment.PaymentStore;
import net.server.lands.engine.api.store.payment.objects.category.PaymentCategory;
import net.server.lands.engine.api.store.payment.objects.plan.PaymentPlan;
import net.server.lands.engine.api.store.payment.objects.product.PaymentProduct;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.store.coupon.CouponMenu;
import net.server.lands.engine.bukkit.util.protocol.ProtocolHandler;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Setter
public class StoreMenu extends Menu {

    private PaymentCategory category;
    private PaymentPlan plan;

    public StoreMenu(Player player, PaymentCategory category) {
        super(player, "Seu Manoel: " + category.getName(), 6);

        this.category = category;
    }

    @Override
    public void build() {
        clear();

        changeTitle();

        handleCategories();
        handleProducts();

        show();
    }

    protected void changeTitle() {
        setTitle("Seu Manoel: " + category.getName() + (plan != null ? ", " + plan.getName() : ""));
        updateTitle();
    }

    protected void handleCategories() {
        int slot = 1, selectedSlot = -1;
        for (PaymentCategory category : PaymentStore.getCategories()) {
            boolean selected = isCategory(category);

            if (selected) {
                selectedSlot = slot;
            }

            Item icon = category.getIcon().clone()
                    .name("§a" + category.getName())
                    .flags(ItemFlag.values())
                    .lore("",
                            !selected ? "§eClique para ver." : "§cVisualizando.")
                    .click(event -> {
                        if (isCategory(category) && plan == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        setPlan(null);
                        setCategory(category);

                        sound(MenuSound.SUCCESS);
                        build();
                    });

            if (isCategory(category))
                icon.unsafeEnchantment(Enchantment.DURABILITY, 1);

            add(slot, icon);

            slot++;
        }

        add(1, 8, Item.of(Material.BOOK, "§aMeus pedidos",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                }));

        for (int glassSlot = 9; glassSlot < 18; glassSlot++) {
            boolean isBelowSelectedCategory = (selectedSlot + 9) == glassSlot;

            add(glassSlot, Item.of(Material.STAINED_GLASS_PANE, isBelowSelectedCategory ? 5 : 7, "§8↑ Categorias",
                    "§8↓ Produtos"));
        }
    }

    protected void handleProducts() {
        List<PaymentPlan> plans = PaymentStore.getPlans(category);

        switch (category.getId().toLowerCase()) {
            case "rank": {

                // Se não tiver nenhum plano selecionado, mostrar os planos
                if (this.plan == null) {

                    int column = 4;
                    for (PaymentPlan plan : plans) {

                        List<String> lore = new ArrayList<>(Arrays.asList(
                                "§8Planos",
                                ""));

                        lore.addAll(handleBenefitsLore(plan));

                        lore.addAll(Arrays.asList(
                                "",
                                "§eClique para visitar."
                        ));

                        add(4, column, plan.getIcon().clone()
                                .name(plan.getColoredName())
                                .lore(lore)
                                .click(event -> {
                                    setPlan(plan);

                                    sound(MenuSound.SUCCESS);
                                    build();
                                }));

                        add(5, column, Item.of(Material.PAPER, plan.getColor() + "Benefícios do " + plan.getName(),
                                        "",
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

                        boolean isBought = Engine.getPaymentData().isBoughtProduct(getPlayer().getUniqueId(), product.getId());

                        List<String> lore = new ArrayList<>(Arrays.asList(
                                "§8" + product.getDescription(),
                                ""));

                        lore.addAll(handleBenefitsLore(plan));

                        lore.addAll(Arrays.asList(
                                "",
                                "§7Preço: §aR$ " + Util.formatDoubleWithoutRounding(product.getPrice()),
                                "",
                                !isBought ? "§eClique para comprar." : "§cProduto adquirido."
                        ));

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

                break;
            }

            case "tag": {
                addErrorButton(31, "§cNão há produtos.");
                break;
            }
        }
    }

    protected List<String> handleBenefitsLore(PaymentPlan plan) {
        List<String> lore = new ArrayList<>();

        List<String> benefits = plan.getBenefits();

        if (benefits.size() > 4) {
            benefits.subList(0, 4).forEach(benefit -> lore.add("§a" + Constant.CHECK_SYMBOL + " §7" + Util.color(benefit)));
        } else
            benefits.forEach(benefit -> lore.add("§a" + Constant.CHECK_SYMBOL + " §7" + Util.color(benefit)));

        return lore;
    }

    protected boolean isCategory(PaymentCategory category) {
        return this.category.getId().equalsIgnoreCase(category.getId());
    }
}
