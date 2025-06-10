package br.lands.dev.hub.menu.collectible.hat;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.hat.HatCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class HatMenu extends Menu {

    private final HubMember member;

    public HatMenu(Player player, HubMember member, Menu last) {
        super(player, "Cabeças", last, 6, 28);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        List<HatCollectible> hatList = Engine.getCollectibleController().list(CollectibleCategory.HAT)
                .stream()
                .map(hat -> (HatCollectible) hat)
                .toList();

        if (hatList.isEmpty())
            addErrorButton(22, "§cNão há cabeças customizadas.");
        else {
            page(hatList, 10, (hat, slot) -> {

                boolean using = member.isUsingCollectible(hat),
                        has = member.hasCollectible(hat.getIdentifier());

                Item icon = has
                        ? Item.of(Material.SKULL_ITEM, 3).skullByBase64(hat.getHeadValue())
                        : Item.of(Material.STAINED_GLASS_PANE, 14);

                icon.name(((using || !has) ? "§c" : "§a") + hat.getName())
                        .lore(!has ? "§cVocê não possui acesso." : using ? "§cSelecionada." : "§eClique para usar.")
                        .click(event -> {

                            if (!has || using) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            CollectibleOperator.start(getPlayer(), hat);

                            getPlayer().sendMessage("§eVocê selecionou a cabeça §6" + hat.getName() + "§e!");
                        });

                add(slot, icon);
            });

            add(getTotalSlots() - 5, Item.of(Material.BARRIER, "§cRemover")
                    .click(event -> {

                        Collectible collectible = member.getActiveCollectible(CollectibleCategory.HAT);

                        if (collectible == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        CollectibleOperator.unload(getPlayer(), CollectibleCategory.HAT);

                        getPlayer().sendMessage("§cA cabeça §e" + collectible.getName() + "§c foi removida.");
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
