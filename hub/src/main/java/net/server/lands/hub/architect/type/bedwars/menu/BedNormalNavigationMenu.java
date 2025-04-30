package net.server.lands.hub.architect.type.bedwars.menu;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.bukkit.menu.arcade.map.MapSelectorMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class BedNormalNavigationMenu extends Menu {

    private final ArcadeType arcade;

    public BedNormalNavigationMenu(Player player, ArcadeType arcade, Menu last) {
        super(player, arcade.getServer().getName() + " " + arcade.getName(), last, 3);

        this.arcade = arcade;
    }

    @Override
    public void build() {
        clear();

        Profile profile = Engine.getProfileController().of(getPlayer().getUniqueId());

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

                    profile.redirectTo(arcade, RoomType.CASUAL);
                }));

        /* Adicionar seletor de mapas */
        add(15, handleMapSelector(profile, arcade));

        if (isReturnable())
            addBackButton();

        show();
    }

    protected Item handleMapSelector(Profile profile, ArcadeType arcade) {
        return Item.of(Material.MAP, "§aSelecionar mapa",
                        "§7Decida o mapa que você",
                        "§7deseja jogar.",
                        "",
                        "§7Exclusivo para §aVIPs",
                        "",
                        "§eClique para ver!")
                .flags(ItemFlag.values())
                .click(event -> {

                    if (!profile.isVip()) {
                        sound(MenuSound.ERROR);
                        profile.send("§cVocê não pode selecionar mapas.");
                        return;
                    }

                    sound(MenuSound.PAGINATED);
                    new MapSelectorMenu(getPlayer(), arcade, RoomType.CASUAL, null, this).build();
                });
    }
}