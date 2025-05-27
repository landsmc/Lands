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
        super(player, "Selecionando favorito...", last, 6, 21);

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
            List<BedItem> yourItems = menu.getItemList();

            List<BedWarsItem> rootItems = BedWarsItem.list().stream()
                    .filter(root -> yourItems.stream().noneMatch(your -> your.getName().equalsIgnoreCase(root.getName())))
                    .collect(Collectors.toList());

            page(rootItems, 10, (item, slot) -> {
                List<String> lore = new ArrayList<>(item.getLore());

                if (!lore.isEmpty())
                    lore.add("");

                lore.add("§eClique para favoritar!");

                add(slot, Item.fromStack(item.getStack())
                        .name("§a" + item.getName())
                        .flags(ItemFlag.values())
                        .lore(lore)
                        .click(event -> {
                            sound(MenuSound.DONE);

                            List<BedItem> itemList = menu.getItemList();

                            itemList.removeIf(root -> root.getSlot() == selectedSlot);
                            itemList.add(new BedItem(selectedSlot, item.getName()));

                            member.updateMenu(menu);

                            getLast().build();
                        }));
            });
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
