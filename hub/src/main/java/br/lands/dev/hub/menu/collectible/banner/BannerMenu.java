package br.lands.dev.hub.menu.collectible.banner;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.banner.BannerCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class BannerMenu extends Menu {

    private final HubMember member;

    public BannerMenu(Player player, HubMember member, Menu last) {
        super(player, "Bandeiras", last, 6, 28);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        List<BannerCollectible> bannerList = Engine.getCollectibleController().list(CollectibleCategory.BANNER)
                .stream()
                .map(emotion -> (BannerCollectible) emotion)
                .toList();

        if (bannerList.isEmpty())
            addErrorButton(22, "§cNão há bandeiras.");
        else {
            page(bannerList, 10, (banner, slot) -> {

                boolean using = member.isUsingCollectible(banner),
                        has = member.hasCollectible(banner.getIdentifier());

                Item icon = has
                        ? banner.component()
                        : Item.of(Material.STAINED_GLASS_PANE, 14);

                icon.name(((using || !has) ? "§c" : "§a") + banner.getName())
                        .lore(!has ? "§cVocê não possui acesso." : using ? "§cSelecionada." : "§eClique para usar.")
                        .click(event -> {

                            if (!has || using) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            CollectibleOperator.start(getPlayer(), banner);

                            getPlayer().sendMessage("§eVocê selecionou a bandeira §6" + banner.getName() + "§e!");
                        });

                add(slot, icon);
            });

            add(getTotalSlots() - 4, Item.of(Material.BARRIER, "§cRemover")
                    .click(event -> {

                        Collectible collectible = member.getActiveCollectible(CollectibleCategory.BANNER);

                        if (collectible == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        CollectibleOperator.unload(getPlayer(), CollectibleCategory.BANNER);

                        getPlayer().sendMessage("§cA bandeira §e" + collectible.getName() + "§c foi removida.");
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
