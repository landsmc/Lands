package br.lands.dev.engine.bukkit.menu.server.skin;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.skin.Skin;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class SkinMenu extends Menu {

    private final Account account;

    public SkinMenu(Player player, Menu last) {
        super(player, "Sua skin", last, 6);

        this.account = Engine.getProfileController().of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        if (account == null)
            addErrorButton("§cNão foi possível carregar os seus dados...");
        else {
            Skin skin = account.getSkin();

            add(13, Item.of(Material.SKULL_ITEM, 3, "§aSuas informações",
                            "§7Fonte: §f" + skin.getName(),
                            "§7Tipo de skin: §f" + skin.getCategory().getName(),
                            "",
                            "§7Última atualização: §f" + DateUtil.getSimpleDate(account.getLastUpdateSkin()))
                    .skullByBase64(skin.getValue()));

            add(29, Item.of(Material.BARRIER, "§cRestaurar",
                            "§7Cansado das skins variadas?",
                            "",
                            "§eClique para voltar a skin padrão.")
                    .click(event -> {
                        close();
                        sound(MenuSound.DONE);

                        getPlayer().performCommand("skin #");
                    }));

            add(31, Item.of(Material.PAINTING, "§aBiblioteca de skins",
                            "§7Acesse a biblioteca de skins e",
                            "§7tenha acesso a diversos estilos.",
                            "",
                            "§eClique para ver.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new SkinCollectionMenu(getPlayer(), this).build();
                    }));

            if (isReturnable())
                addBackButton();
            else
                addCloseButton();
        }

        show();
    }
}
