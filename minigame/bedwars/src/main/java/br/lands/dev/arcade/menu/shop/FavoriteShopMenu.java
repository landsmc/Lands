package br.lands.dev.arcade.menu.shop;

import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedShop;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import br.lands.dev.engine.member.type.bedwars.objects.menu.item.BedItem;
import br.lands.dev.engine.member.type.bedwars.objects.menu.type.BedMenuType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FavoriteShopMenu extends Menu {

    private final Arena arena;

    private final BedMember member;
    private final BedWarsItem item;

    public FavoriteShopMenu(Player player, BedWarsItem item, Menu last) {
        super(player, "Selecionando espaço...", last, 6, 21);

        User user = (User) User.of(player.getUniqueId());

        this.arena = user.getArena();
        this.member = user.getMember();

        this.item = item;
    }

    @Override
    public void build() {
        clear();

        List<BedItem> list = member.getMenu(BedMenuType.FAVORITE).getItemList()
                .stream()
                .filter(item -> {
                    BedWarsItem root = BedWarsItem.of(item.getName());

                    if (root != null && (root.isAxe() || root.isPickaxe()) && !root.name().contains("DIAMOND"))
                        return false;

                    return true;
                })
                .toList();

        /* Adicionando item selecionado */
        List<String> lore = new ArrayList<>();

        lore.add("");
        lore.addAll(item.getLore());
        lore.addAll(List.of("", "§eAdicionando..."));

        add(4, Item.fromStack(item.getStack())
                .name("§c" + item.getName())
                .lore(lore));

        /* Adicionando Espaços Vázios */
        int slot = 19, last = slot;
        for (int i = 0; i < getMaxItems(); i++) {
            int finalSlot = slot;

            BedItem item = list.stream().filter(root -> root.getSlot() == finalSlot).findFirst().orElse(null);

            if (item != null) {
                BedWarsItem root = BedWarsItem.of(item.getName());

                if (root != null && !root.isAvailableForMode(arena.getType())) {
                    add(slot, buildIncompatibleItem());
                } else
                    add(slot, buildEmptySpace());
            } else
                add(slot, buildEmptySpace());

            slot++;
            if (slot == (last + 7)) {
                slot += 2;
                last = slot;
            }
        }

        // Adicionando os itens favoritos do jogador
        for (BedItem root : list) {
            BedWarsItem item = BedWarsItem.of(root.getName());

            if (item == null) continue;

            if (!item.isAvailableForMode(arena.getType()))
                add(root.getSlot(), buildIncompatibleItem());
            else
                add(root.getSlot(), buildItem(item));
        }

        if (isReturnable())
            addBackButton(45);

        show();
    }

    protected Item buildItem(BedWarsItem item) {

        Item icon = Item.fromStack(item.getStack());

        String name = (item.isPickaxe() || item.isAxe())
                ? item.getName().split(" ")[0]
                : item.getName();

        return icon
                .name("§a" + name)
                .flags(ItemFlag.values())
                .lore("§7Você não pode mexer.");
    }

    protected Item buildEmptySpace() {
        return Item.of(Material.STAINED_GLASS_PANE, 14, "§cEspaço vázio!",
                        "§eClique para selecionar!")
                .click(event -> {

                    BedWarsItem toSet = item;

                    if (toSet.isPickaxe() || toSet.isAxe())
                        toSet = item.isPickaxe() ? BedWarsItem.TOOLS_DIAMOND_PICKAXE : BedWarsItem.TOOLS_DIAMOND_AXE;

                    member.setFavoriteItem(event.getSlot(), toSet);

                    sound(MenuSound.DONE);

                    new ShopMenu(getPlayer(), BedShop.FAVORITE).build();
                });
    }

    protected Item buildIncompatibleItem() {
        return Item.of(Material.STAINED_GLASS_PANE, 14, "§cItem incompatível!",
                "§7Este espaço está ocupado",
                "§7por um item incompatível.");
    }
}
