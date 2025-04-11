package net.server.lands.arcade.game.list.arena.objects.kit.menu;

import net.server.lands.arcade.game.list.arena.objects.controller.KitController;
import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.user.provider.types.ArenaUser;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ShopMenu extends Menu {

    private final ArenaUser user;

    public ShopMenu(Player player) {
        super(player, "Loja de Kits", 6, 21);

        this.user = (ArenaUser) ArenaUser.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        PvPMember member = user.getMember();

        List<Kit> list = KitController.getKitsUserDontHave(getPlayer());

        if (list.isEmpty())
            addErrorButton("§cVocê já possui todos os kits!");
        else {

            page(list, 10, (kit, slot) -> {

                boolean canBuy = member.getCoins() >= kit.getPrice();

                List<String> lore = new ArrayList<>(kit.getDescription());

                lore.addAll(Arrays.asList(
                        "",
                        "§7Preço: §6" + Util.formatNumber(kit.getPrice()) + " coins",
                        canBuy ? "§aClique para adquirir!" : "§cFaltam coins."
                ));

                add(slot, Item.fromStack(kit.getIcon())
                        .flags(ItemFlag.values())
                        .name("§a" + kit.getName())
                        .lore(lore)
                        .click(event -> {

                            if (!canBuy) {
                                sound(MenuSound.ERROR);
                                getPlayer().sendMessage("§cVocê não tem coins suficientes para comprar este kit.");
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            kit.setKit(getPlayer());
                            getPlayer().sendMessage("§aVocê adquiriu o kit " + kit.getName() + ".");
                        }));
            });
        }

        add(getTotalSlots() - 5, Item.of(Material.EMERALD, "§7Coins: §6" + Util.formatNumber(member.getCoins())));

        show();
    }
}
