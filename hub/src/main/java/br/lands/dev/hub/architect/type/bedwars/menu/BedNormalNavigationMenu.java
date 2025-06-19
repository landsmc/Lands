package br.lands.dev.hub.architect.type.bedwars.menu;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.bukkit.menu.arcade.map.MapSelectorMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class BedNormalNavigationMenu extends Menu {

    private final ArcadeType arcade;

    private final RoomType type;

    public BedNormalNavigationMenu(Player player, ArcadeType arcade, Menu last) {
        this(player, arcade, RoomType.CASUAL, last);
    }

    public BedNormalNavigationMenu(Player player, ArcadeType arcade, RoomType type, Menu last) {
        super(player, arcade.getServer().getName() + " " + arcade.getName(), last, 3);

        this.arcade = arcade;
        this.type = type;
    }

    @Override
    public void build() {
        clear();

        Account account = Engine.getAccountController().of(getPlayer().getUniqueId());

        add(11, Item.of(Material.FIREWORK, "§aProcurar partida",
                        "§7" + Util.formatNumber(Engine.getArcadeData().getCurrentPlayers(arcade)) + " jogando agora.",
                        "",
                        "§eClique para jogar!")
                .updater(view -> {
                    if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                    Item item = getContents().get(11);

                    if (item != null) {
                        List<String> lore = item.getMeta().getLore();

                        lore.set(0, "§7" + Util.formatNumber(Engine.getArcadeData().getCurrentPlayers(arcade)) + " jogando agora.");

                        item.lore(lore);

                        view.setItem(11, item);
                        getPlayer().updateInventory();
                    }
                })
                .click(event -> {
                    close();
                    sound(MenuSound.DONE);

                    account.redirectTo(arcade, type);
                }));

        /* Adicionar seletor de mapas */
        add(15, handleMapSelector(account, arcade));

        if (isReturnable())
            addBackButton();

        show();
    }

    protected Item handleMapSelector(Account account, ArcadeType arcade) {
        return Item.of(Material.MAP, "§aSelecionar mapa",
                        "§7Decida o mapa que você",
                        "§7deseja jogar.",
                        "",
                        "§7Exclusivo para §aVIPs",
                        "",
                        "§eClique para ver!")
                .flags(ItemFlag.values())
                .click(event -> {

                    if (!account.isVip()) {
                        sound(MenuSound.ERROR);
                        account.send("§cVocê não pode selecionar mapas.");
                        return;
                    }

                    sound(MenuSound.PAGINATED);
                    new MapSelectorMenu(getPlayer(), arcade, type, null, this).build();
                });
    }
}