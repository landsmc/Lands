package net.server.lands.engine.bukkit.menu.server.skin;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class SkinMenu extends Menu {

    private final Profile profile;

    public SkinMenu(Player player, Menu last) {
        super(player, "Sua skin", last, 6);

        this.profile = Engine.getProfileController().of(player.getUniqueId());
    }

    @Override
    public void handle() {
        clear();

        if (profile == null)
            addErrorButton("§cNão foi possível carregar os seus dados...");
        else {
            Skin skin = profile.getSkin();

            addItem(13, Item.of(Material.SKULL_ITEM, 3, "§aSuas informações",
                            "§7Fonte: §f" + skin.getName(),
                            "§7Tipo de skin: §f" + skin.getCategory().getName(),
                            "",
                            "§7Última atualização: §f" + DateUtil.getSimpleDate(profile.getLastUpdateSkin()))
                    .skullByBase64(skin.getValue()));

            addItem(29, Item.of(Material.BARRIER, "§cRestaurar",
                            "§7Cansado das skins variadas?",
                            "",
                            "§eClique para voltar a skin padrão.")
                    .click(event -> {
                        close();
                        sound(MenuSound.DONE);

                        getPlayer().performCommand("skin #");
                    }));

            addItem(31, Item.of(Material.PAINTING, "§aBiblioteca de skins",
                            "§7Acesse a biblioteca de skins e",
                            "§7tenha acesso a diversos estilos.",
                            "",
                            "§eClique para ver.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new SkinCollectionMenu(getPlayer(), this).handle();
                    }));

            if (isReturnable())
                addBackButton();
            else
                addCloseButton();
        }

        display();
    }
}
