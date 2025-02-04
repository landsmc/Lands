package net.server.lands.engine.bukkit.menu.server.skin;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.api.skin.library.SkinLibrary;
import net.server.lands.engine.api.skin.library.collection.SkinCollection;
import net.server.lands.engine.api.skin.library.collection.cache.SkinCollectionCacheLoader;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.api.protocol.ProtocolHandler;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class SkinCollectionMenu extends Menu {

    private final Profile profile;

    private SkinCollection collection;

    public SkinCollectionMenu(Player player, Menu last) {
        super(player, "Biblioteca de skins", last, 6, 21);

        this.profile = Engine.getProfileController().of(player.getUniqueId());
    }

    @Override
    public void handle() {
        clear();

        List<SkinLibrary> list = SkinCollectionCacheLoader.getAllSkins();

        if (list.isEmpty())
            addErrorButton("§cNão há skins disponíveis...");
        else {
            buildPageItems(list, 10, (skin, slot) -> {
                boolean isUsing = profile.isUsingSkin(skin.getTexture());

                addItem(slot, Item.of(Material.SKULL_ITEM, 3, (isUsing ? "§c" : "§a") + skin.getName(),
                                "§7Coleção: " + skin.getCollection().getColoredName(),
                                "§7Postado em: §f" + DateUtil.getSimpleDate(skin.getCreatedAt()),
                                "",
                                (isUsing ? "§cSelecionada." : "§eClique para selecionar."))
                        .skullByBase64(skin.getValue())
                        .click(event -> {

                            if (isUsing) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            Skin object = new Skin(skin.getCategory(), skin.getId(), skin.getName(), skin.getTexture());

                            profile.setSkin(object);

                            ProtocolHandler.changePlayerSkin(getPlayer(), object);

                            profile.send("§aA skin " + skin.getName() + " foi selecionada.");
                        }));
            });
        }

        if (isReturnable())
            addBackButton();

        display();
    }
}
