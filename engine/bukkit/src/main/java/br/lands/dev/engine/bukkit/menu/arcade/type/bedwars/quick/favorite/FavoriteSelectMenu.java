package br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.quick.favorite;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import br.lands.dev.engine.member.type.bedwars.objects.menu.BedMenuMetadata;
import br.lands.dev.engine.member.type.bedwars.objects.menu.item.BedItem;
import br.lands.dev.engine.member.type.bedwars.objects.menu.type.BedMenuType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FavoriteSelectMenu extends Menu {

    private final BedMember member;

    private final int selectedSlot;

    public FavoriteSelectMenu(Player player, BedMember member, Menu last, int selectedSlot) {
        super(player, "Seleção de favorito", last, 6, 21);

        this.member = member;
        this.selectedSlot = selectedSlot + 9;
    }

    @Override
    public void build() {
        clear();

        BedMenuMetadata menu = member.getMenu(BedMenuType.FAVORITE);

        if (menu == null)
            addErrorButton("§cNão foi possível visualizar o inventário...");
        else {
            List<BedItem> favoriteItems = menu.getItemList();

            List<BedWarsItem> rootItems = BedWarsItem.list()
                    .stream()
                    .filter(root -> {
                        if ((root.isAxe() || root.isPickaxe()) && !root.name().contains("DIAMOND")) return false;

                        return favoriteItems.stream()
                                .noneMatch(fav -> fav.getName().equalsIgnoreCase(root.getName()));
                    })
                    .toList();

            page(rootItems, 10, (item, slot) -> add(slot, buildFavoriteItem(menu, item)));
        }

        if (isReturnable())
            addBackButton();

        show();
    }

    protected Item buildFavoriteItem(BedMenuMetadata menu, BedWarsItem item) {
        Item icon = Item.fromStack(item.getStack());

        if (item.isAxe() || item.isPickaxe())
            icon = buildToolItem(item);
        else
            icon.name("§a" + item.getName());

        List<String> lore = new ArrayList<>(item.getLore());

        if (!lore.isEmpty())
            lore.add("");

        lore.add("§eClique para destacar.");

        return icon
                .lore(lore)
                .flags(ItemFlag.values())
                .click(event -> {
                    sound(MenuSound.DONE);

                    List<BedItem> itemList = menu.getItemList();

                    itemList.removeIf(root -> root.getSlot() == selectedSlot);
                    itemList.add(new BedItem(selectedSlot, item.getName()));

                    member.updateMenu(menu);

                    getLast().build();
                });
    }

    protected Item buildToolItem(BedWarsItem item) {
        Item icon = Item.fromStack(item.getStack());

        String name = item.getName().split(" ")[0];

        return icon.name("§a" + name);
    }
}
