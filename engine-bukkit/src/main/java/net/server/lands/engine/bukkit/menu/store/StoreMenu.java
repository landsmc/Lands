package net.server.lands.engine.bukkit.menu.store;

import lombok.Setter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.pix.cache.PixCache;
import net.server.lands.engine.api.pix.category.PixCategory;
import net.server.lands.engine.api.pix.order.product.OrderProduct;
import net.server.lands.engine.api.pix.plan.PixPlan;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.api.protocol.ProtocolHandler;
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

    private PixCategory category;
    private PixPlan plan;

    public StoreMenu(Player player, PixCategory category) {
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
        for (PixCategory category : PixCache.getCategories()) {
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
        List<PixPlan> plans = PixCache.getPlans(category);

        switch (category.getId().toLowerCase()) {
            case "rank": {

                // Se não tiver nenhum plano selecionado, mostrar os planos
                if (this.plan == null) {

                    int column = 4;
                    for (PixPlan plan : plans) {

                        List<String> lore = new ArrayList<>(Arrays.asList(
                                "§8Planos",
                                ""));

                        List<String> benefits = plan.getBenefits();

                        if (benefits.size() > 4) {
                            benefits.subList(0, 4).forEach(benefit -> lore.add("§a" + Constant.CHECK_SYMBOL + " §7" + Util.color(benefit)));
                            lore.add("§b+" + (benefits.size() - 4) + "...");
                        } else
                            benefits.forEach(benefit -> lore.add("§a" + Constant.CHECK_SYMBOL + " §7" + Util.color(benefit)));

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
                    for (OrderProduct product : plan.getProducts()) {

                        List<String> lore = new ArrayList<>(Arrays.asList(
                                "§8" + product.getDescription(),
                                ""));

                        List<String> benefits = plan.getBenefits();

                        if (benefits.size() > 4) {
                            benefits.subList(0, 4).forEach(benefit -> lore.add("§a" + Constant.CHECK_SYMBOL + " §7" + Util.color(benefit)));
                            lore.add("§b+" + (benefits.size() - 4) + "...");
                        } else
                            benefits.forEach(benefit -> lore.add("§a" + Constant.CHECK_SYMBOL + " §7" + Util.color(benefit)));

                        lore.addAll(Arrays.asList(
                                "",
                                "§7Preço: §aR$ " + Util.formatNumberWithComma(product.getPrice()),
                                "",
                                "§eClique para saber mais."
                        ));

                        add(4, column, product.getIcon().clone()
                                .name(plan.getColor() + Util.color(product.getName()))
                                .amount(column == 3 ? 1 : column == 4 ? 3 : 64)
                                .lore(lore)
                                .click(event -> {
                                    sound(MenuSound.PAGINATED);

                                    ProtocolHandler.openBook(getPlayer(), plan.getBook());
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

    protected boolean isCategory(PixCategory category) {
        return this.category.getId().equalsIgnoreCase(category.getId());
    }
}
