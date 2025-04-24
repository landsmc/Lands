package net.server.lands.engine.bukkit.menu.arcade.type.bedwars.quick.share;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.BedWarsItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.BedMenuMetadata;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.item.BedItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.type.BedMenuType;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.share.FavoriteItemShare;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.List;

public class ShareMenu extends Menu {

    private BedMember member;

    private final FavoriteItemShare share;

    public ShareMenu(Player player, FavoriteItemShare share) {
        super(player, "Favoritos de " + share.getSenderName(), 6, 21);

        this.member = (BedMember) Engine.getMemberController().of(player.getUniqueId(), ServerType.BEDWARS);

        this.share = share;
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton("§cNão foi possível recolher os seus dados...");
        else {

            /* Adicionando Espaços Vázios */
            int emptySlot = 10, last = emptySlot;
            for (int i = 0; i < getMaxItems(); i++) {
                add(emptySlot, Item.of(Material.STAINED_GLASS_PANE, 14, "§cEspaço vázio!",
                        "§7Este é um espaço para",
                        "§7item favorito."));

                emptySlot++;
                if (emptySlot == (last + 7)) {
                    emptySlot += 2;
                    last = emptySlot;
                }
            }

            List<BedItem> list = share.getItems();

            for (BedItem item : list) {
                BedWarsItem root = BedWarsItem.of(item.getName());

                if (root == null) continue;

                List<String> lore = new ArrayList<>(root.getLore());

                if (lore.isEmpty())
                    lore.add("§7Sem descrição.");

                add(item.getSlot(), Item.fromStack(root.getStack())
                        .name("§a" + root.getName())
                        .flags(ItemFlag.values())
                        .lore(lore));
            }

            BedMenuMetadata menu = member.getMenu(BedMenuType.FAVORITE);

            add(getTotalSlots() - 1, Item.of(Material.WOOL, 5, "§aSalvar favoritos",
                            "§7Clique para copiar os",
                            "§7favoritos de " + share.getSenderName() + ".",
                            "",
                            "§c§lAVISO: §cSubstituirá os",
                            "§cfavoritos atuais.")
                    .click(event -> {
                        close();
                        sound(MenuSound.DONE);

                        menu.getItemList().clear();
                        menu.getItemList().addAll(list);

                        member.updateMenu(menu);

                        getPlayer().sendMessage("§aOs favoritos de " + share.getSenderName() + "§a foram copiados.");

                        FavoriteItemShare.remove(share);
                    }));
        }

        addCloseButton();

        show();
    }
}
