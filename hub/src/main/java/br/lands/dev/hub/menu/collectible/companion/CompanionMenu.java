package br.lands.dev.hub.menu.collectible.companion;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.companion.CompanionCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class CompanionMenu extends Menu {

    private final HubMember member;

    public CompanionMenu(Player player, HubMember member, Menu last) {
        super(player, "Companheiros", last, 6, 28);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        List<CompanionCollectible> companionList = Engine.getCollectibleController().list(CollectibleCategory.COMPANION)
                .stream()
                .map(companion -> (CompanionCollectible) companion)
                .toList();

        if (companionList.isEmpty())
            addErrorButton(22, "§cNão há companheiros.");
        else {
            page(companionList, 10, (companion, slot) -> {

                boolean using = member.isUsingCollectible(companion),
                        has = member.hasCollectible(companion.getIdentifier());

                Item icon = has
                        ? companion.getIcon()
                        : Item.of(Material.STAINED_GLASS_PANE, 14);

                icon.name(((using || !has) ? "§c" : "§a") + companion.getName())
                        .lore(!has ? "§cVocê não possui acesso." : using ? "§cSelecionada." : "§eClique para usar.")
                        .click(event -> {

                            if (!has || using) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            CollectibleOperator.start(getPlayer(), companion);

                            getPlayer().sendMessage("§eVocê selecionou o companheiro §6" + companion.getName() + "§e!");
                        });

                add(slot, icon);
            });

            add(getTotalSlots() - 4, Item.of(Material.BARRIER, "§cRemover")
                    .click(event -> {

                        Collectible collectible = member.getActiveCollectible(CollectibleCategory.COMPANION);

                        if (collectible == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        CollectibleOperator.unload(getPlayer(), CollectibleCategory.COMPANION);

                        getPlayer().sendMessage("§cO companheiro §e" + collectible.getName() + "§c foi removido.");
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
