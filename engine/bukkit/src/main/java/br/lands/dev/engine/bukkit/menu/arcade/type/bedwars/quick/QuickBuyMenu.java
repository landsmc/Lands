package br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.quick;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.quick.favorite.FavoriteSelectMenu;
import br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.quick.share.ShareSearchMenu;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedShop;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import br.lands.dev.engine.member.type.bedwars.objects.menu.BedMenuMetadata;
import br.lands.dev.engine.member.type.bedwars.objects.menu.item.BedItem;
import br.lands.dev.engine.member.type.bedwars.objects.menu.type.BedMenuType;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.share.ShareType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuickBuyMenu extends Menu {

    private final BedMember member;

    public QuickBuyMenu(Player player, BedMember member, Menu last) {
        super(player, "Editar " + BedShop.FAVORITE.getName().toLowerCase(), last, 6, 21);

        this.member = member;

        setAllowClickItemWithQuantity(true);
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton("§cNão foi possível recolher os seus dados...");
        else {

            BedMenuMetadata menu = member.getMenu(BedMenuType.FAVORITE);

            if (menu == null)
                addErrorButton("§cNão foi possível visualizar o seu inventário...");
            else {

                /* Adicionando Espaços Vázios */
                int emptySlot = 10, last = emptySlot;
                for (int i = 0; i < getMaxItems(); i++) {
                    int finalEmptySlot = emptySlot;

                    add(emptySlot, Item.of(Material.STAINED_GLASS_PANE, 14, "§cEspaço vázio!",
                                    "§7Este é um espaço para",
                                    "§7item favorito.",
                                    "",
                                    "§eClique esquerdo§7 para definir.")
                            .click(event -> {
                                if (event.isLeftClick()) {
                                    sound(MenuSound.PAGINATED);
                                    new FavoriteSelectMenu(getPlayer(), member, this, finalEmptySlot).build();
                                } else
                                    sound(MenuSound.ERROR);
                            }));

                    emptySlot++;
                    if (emptySlot == (last + 7)) {
                        emptySlot += 2;
                        last = emptySlot;
                    }
                }

                List<BedItem> list = menu.getItemList();

                for (BedItem item : list) {
                    BedWarsItem root = BedWarsItem.of(item.getName());

                    if (root == null) continue;

                    // Se for picareta ou machado, e não for diamante, não mostrar
                    if ((root.isAxe() || root.isPickaxe()) && !root.name().contains("DIAMOND")) continue;

                    add(item.getSlot() - 9, buildFavoriteItem(item, root));
                }

                /* My Share */
                ShareType share = member.getMetadata().getShare();

                List<String> myShareLore = new ArrayList<>(share.getLore());

                myShareLore.addAll(Arrays.asList(
                        "",
                        "§7Opções disponíveis:"
                ));

                for (ShareType search : ShareType.values()) {
                    myShareLore.add(" " + search.getColor() + (share.equals(search) ? Constant.ARROW_ALT_SYMBOL + " " : "") + search.getName());
                }

                myShareLore.addAll(Arrays.asList(
                        "",
                        "§eClique para alterar."));

                int id = share.equals(ShareType.MEDIUM) ? 4 : share.equals(ShareType.HARD) ? 1 : share.equals(ShareType.MAX) ? 14 : 7;

                add(getTotalSlots() - 9, Item.of(Material.WOOL, id, "§aGerenciar", myShareLore)
                        .click(event -> {
                            sound(MenuSound.DONE);

                            member.setShare(share.next());

                            build();
                        }));

                add(getTotalSlots() - 1, Item.of(Material.ANVIL, "§aCompartilhar",
                                "§7Transmita os seus itens",
                                "§7para outros jogadores.",
                                "",
                                "§eClique para compartilhar.")
                        .click(event -> {
                            sound(MenuSound.PAGINATED);
                            new ShareSearchMenu(getPlayer(), list, this).build();
                        }));
            }
        }

        if (isReturnable())
            addBackButton();

        show();
    }

    protected Item buildFavoriteItem(BedItem bedItem, BedWarsItem item) {
        Item icon = Item.fromStack(item.getStack());

        if (item.isAxe() || item.isPickaxe())
            icon = buildToolItem(item);
        else
            icon.name("§a" + item.getName());

        List<String> lore = new ArrayList<>(item.getLore());

        if (lore.isEmpty())
            lore.add("§7Sem descrição.");

        lore.addAll(Arrays.asList(
                "",
                "§eClique esquerdo§7 para substituir.",
                "§eClique direito§7 para remover."
        ));

        return icon
                .lore(lore)
                .flags(ItemFlag.values())
                .click(event -> {
                    if (event.isRightClick()) {
                        sound(MenuSound.DONE);

                        member.removeFavoriteItem(item);

                        build();
                        return;
                    }

                    if (event.isLeftClick()) {
                        sound(MenuSound.PAGINATED);

                        new FavoriteSelectMenu(getPlayer(), member, this, bedItem.getSlot() - 9).build();
                    }
                }) ;
    }

    protected Item buildToolItem(BedWarsItem item) {
        Item icon = Item.fromStack(item.getStack());

        String name = item.getName().split(" ")[0];

        return icon.name("§a" + name);
    }
}
