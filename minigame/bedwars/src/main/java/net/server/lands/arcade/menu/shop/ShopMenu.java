package net.server.lands.arcade.menu.shop;

import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.generator.objects.level.GeneratorLevel;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.context.UserContext;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedOre;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedShop;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.BedWarsItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.flag.BedItemFlag;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.item.BedItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.type.BedMenuType;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ShopMenu extends Menu {

    private final User user;

    private final BedMember member;
    private final Arena arena;

    private final Team team;

    @Setter
    private BedShop shop;

    public ShopMenu(Player player, BedShop shop) {
        super(player, "Loja: " + shop.getName(), 6, 21);

        this.user = (User) User.of(player.getUniqueId());

        this.member = user.getMember();
        this.arena = user.getArena();

        this.team = user.getTeam();

        this.shop = shop;

        setAllowClickItemWithQuantity(true);
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton("§cNão foi possível recolher os dados...");
        else {

            // Adicionar vidros abaixo dos ícones de lojas
            for (int i = 9; i < 18; i++)
                add(i, Item.of(Material.STAINED_GLASS_PANE, 7, "§8↑ Categorias", "§8↓ Itens"));

            // Adicionar ícones de lojas no topo
            int shopSlot = 1;
            for (BedShop shop : BedShop.values()) {
                boolean activeIcon = this.shop.equals(shop);

                add(1, shopSlot, Item.fromStack(shop.getIcon())
                        .name((activeIcon ? "§c" : "§a") + shop.getName())
                        .lore(activeIcon ? "§cVisualizando." : "§eClique para ver!")
                        .click(event -> {
                            if (this.shop.equals(shop)) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            setShop(shop);
                            setTitle("Loja: " + shop.getName());

                            sound(MenuSound.PAGINATED);
                            build();
                        }));

                if (activeIcon)
                    add(2, shopSlot, Item.of(Material.STAINED_GLASS_PANE, 5, "§8↑ Categorias", "§8↓ Itens"));

                shopSlot++;
            }

            // Renderizando itens da loja
            handleItemList();
        }

        show();
    }

    protected void handleItemList() {
        if (!shop.equals(BedShop.FAVORITE)) {
            // Renderizar inventário da loja

            List<BedWarsItem> list = BedWarsItem.list(shop)
                    .stream().filter(item -> item.isAvailableForMode(arena.getType()))
                    .collect(Collectors.toList());

            if (list.isEmpty())
                addErrorButton(31, "§cNão há itens disponíveis...");
            else
                page(list, 19, (item, slot) -> add(slot, buildItem(item)));

        } else {
            // Renderizar inventário de favoritos

            // Moldar espaços vázios da loja
            int emptySlot = 19, lastEmptySlot = emptySlot;
            for (int i = 0; i < getMaxItems(); i++) {

                add(emptySlot, Item.of(Material.STAINED_GLASS_PANE, 14, "§cEspaço vázio!",
                        "§7Este é um espaço para",
                        "§7item favorito."));

                emptySlot++;
                if (emptySlot == (lastEmptySlot + 7)) {
                    emptySlot += 2;
                    lastEmptySlot = emptySlot;
                }
            }

            List<BedItem> favorites = member.getMenu(BedMenuType.FAVORITE).getItemList();

            for (BedItem favorite : favorites) {
                BedWarsItem item = BedWarsItem.of(favorite.getName());

                if (item == null) continue;

                if (!item.isAvailableForMode(arena.getType()))
                    add(favorite.getSlot(), Item.of(Material.STAINED_GLASS_PANE, 14, "§cItem incompatível!",
                            "§7Este espaço está ocupado",
                            "§7por um item incompatível."));
                else
                    add(favorite.getSlot(), buildItem(item));

            }
        }
    }

    protected Item buildItem(BedWarsItem item) {
        BedOre ore = item.getOre();

        UserContext context = user.getContext();

        Item model = Item.fromStack(item.getStack())
                .flags(ItemFlag.values());

        List<String> lore = new ArrayList<>(Collections.singletonList(
                "§7Preço: " + ore.getValue(item.getPrice())
        ));

        if (!item.getLore().isEmpty()) {
            lore.add("");
            lore.addAll(item.getLore());
        }

        lore.add("");
        lore.add("§eClique com §bShift§e para " + (member.isFavoriteItem(item) ? "desfavoritar" : "favoritar") + "!");

        String titleColor, stateLore;

        if (item.hasFlag(BedItemFlag.CAN_BUY_AFTER_BED_BREAK) && arena.hasTeamsWithBed()) {
            titleColor = "§c";
            stateLore = "§cDisponível apenas quando não há camas vivas.";
        } else {
            titleColor = user.canBuyItem(item) ? "§a" : "§c";

            stateLore = user.hasArmor(item) ? "§cArmadura comprada."
                    : user.hasTool(item) || context.isPurchasedShears() && item.equals(BedWarsItem.TOOLS_SHEARS)
                    ? "§cFerramenta comprada."
                    : item.equals(BedWarsItem.UTIL_TRACKING) && context.getTracker().isActive()
                    ? "§cRastreador adquirido."
                    : !user.canBuyItem(item)
                    ? "§cVocê não possui " + ore.getName() + " suficientes."
                    : "§eClique para comprar!";
        }

        lore.add(stateLore);

        return model.name(titleColor + item.getName())
                .lore(lore)
                .click(event -> {
                    if (event.isShiftClick()) {
                        sound(MenuSound.PAGINATED);

                        // Abrir seleção de favoritos
                        if (!member.isFavoriteItem(item)) {
                            new FavoriteShopMenu(getPlayer(), item, this).build();
                        } else {
                            // Excluir item dos favoritos
                            member.removeFavoriteItem(item);

                            build();
                        }

                        return;
                    }

                    // Lidar com a compra do item
                    if (item.hasFlag(BedItemFlag.CAN_BUY_AFTER_BED_BREAK) && arena.hasTeamsWithBed()) {
                        sound(MenuSound.ERROR);

                        getPlayer().sendMessage("§cVocê não pode comprar " + item.getName() + " com camas vivas.");
                        return;
                    }

                    if (item.equals(BedWarsItem.UTIL_TRACKING) && context.getTracker().isActive()) {
                        sound(MenuSound.ERROR);

                        getPlayer().sendMessage("§cVocê já adquiriu o Rastreador.");
                        return;
                    }

                    // Comprar Ovo de Pontes somente na Esmeralda II
                    if (arena.isType(RoomType.COMPETITIVE) && item.equals(BedWarsItem.UTIL_EGG) && arena.getGeneratorsLevel(BedOre.EMERALD) != GeneratorLevel.TWO) {
                        sound(MenuSound.ERROR);

                        getPlayer().sendMessage("§cO " + item.getName() + " só pode ser adquirido na Esmeralda II.");
                        return;
                    }

                    if (!user.canBuyItem(item)) {
                        sound(MenuSound.ERROR);

                        getPlayer().sendMessage("§cVocê não tem " + ore.getName().toLowerCase() + " suficientes.");
                        return;
                    }

                    if (context.isPurchasedShears() && item.equals(BedWarsItem.TOOLS_SHEARS)) {
                        sound(MenuSound.ERROR);

                        getPlayer().sendMessage("§cVocê já adquiriu a " + item.getName() + "!");
                        return;
                    }

                    PlayerInventory inv = getPlayer().getInventory();

                    Item stack = Item.fromStack(item.getStack());

                    if (item.isType(BedShop.COMBAT) || item.isType(BedShop.ARMOR) || item.isType(BedShop.TOOLS)
                            || item.isType(BedShop.ARTILLERY) || item.equals(BedWarsItem.TOOLS_SHEARS))
                        stack.unbreakable();

                    if (item.isType(BedShop.ARMOR)) {
                        if (!handleArmorPurchase(inv, item))
                            return;
                    } else if (item.isToolPickaxe() || item.isToolAxe())
                        handleToolPurchase(item);
                    else if (stack.isSword()) {
                        // Substituir a espada do inventário
                        if (BukkitUtil.hasItemInInventory(getPlayer(), Material.WOOD_SWORD))
                            BukkitUtil.replaceItemByType(getPlayer(), Material.WOOD_SWORD, stack);
                        else
                            inv.addItem(stack);

                        // Encantar espadas
                        if (team.hasSword())
                            team.getSword().applyEnchantment(getPlayer());
                    } else if (item.isColored()) {
                        int hexColor = ColorUtil.getIdByColor(user.getTeam().getColor());

                        ItemStack itemStack = BukkitUtil.getItemByType(getPlayer(), stack.getType());

                        int itemAmount = itemStack != null ? itemStack.getAmount() + stack.getAmount() : stack.getAmount();

                        stack.durability(hexColor);

                        if (itemAmount <= inv.getMaxStackSize()) {
                            stack.setAmount(itemAmount);

                            BukkitUtil.replaceItemByType(getPlayer(), stack.getType(), stack);
                        } else
                            inv.addItem(stack);

                    } else {

                        /* Setando a tesoura como comprada */
                        if (item.equals(BedWarsItem.TOOLS_SHEARS) && !context.isPurchasedShears())
                            context.setPurchasedShears(true);

                        if (item.equals(BedWarsItem.UTIL_TRACKING) && !context.getTracker().isActive())
                            context.getTracker().setActive(true);

                        inv.addItem(stack);
                    }

                    // Efetuando a compra do item
                    sound(MenuSound.DONE);
                    user.removeOre(item);

                    build();

                    getPlayer().sendMessage("§eVocê comprou §a" + item.getName() + "§e.");
                });
    }

    protected boolean handleArmorPurchase(PlayerInventory inv, BedWarsItem item) {
        if (user.hasArmor(item)) {
            sound(MenuSound.ERROR);

            getPlayer().sendMessage("§cA armadura " + item.getName() + " já foi adquirida.");
            return false;
        }

        String name = item.name().split("_")[1].toUpperCase();

        inv.setLeggings(Item.of(Material.getMaterial(name + "_LEGGINGS")).unbreakable());
        inv.setBoots(Item.of(Material.getMaterial(name + "_BOOTS")).unbreakable());

        user.getContext().setArmorItem(item);

        // TODO: Lidar com armaduras encantadas caso a ilha possua encantamentos.
        if (team.hasArmor())
            team.getArmor().applyEnchantment(getPlayer());

        return true;
    }

    protected void handleToolPurchase(BedWarsItem item) {
        if (item.isToolPickaxe()) {
            if (item.isInferior(user.getContext().getPickaxeItem())) {
                sound(MenuSound.ERROR);

                getPlayer().sendMessage("§cVocê já possui uma picareta superior!");
                return;
            }

            Material pickaxe = user.getContext().getPickaxeItem() == null ? Material.WOOD_PICKAXE : user.getContext().getPickaxeItem().getStack().getType();

            BukkitUtil.replaceItemByType(getPlayer(), pickaxe, Item.fromStack(item.getStack()).unbreakable());

            user.getContext().setPickaxeItem(item);
        } else if (item.isToolAxe()) {
            if (item.isInferior(user.getContext().getAxeItem())) {
                sound(MenuSound.ERROR);

                getPlayer().sendMessage("§cVocê já possui um machado superior!");
                return;
            }

            Material axe = user.getContext().getAxeItem() == null ? Material.WOOD_AXE : user.getContext().getAxeItem().getStack().getType();

            BukkitUtil.replaceItemByType(getPlayer(), axe, Item.fromStack(item.getStack()).unbreakable());

            user.getContext().setAxeItem(item);
        }
    }
}
