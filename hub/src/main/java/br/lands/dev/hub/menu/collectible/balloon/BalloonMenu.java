package br.lands.dev.hub.menu.collectible.balloon;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.balloon.BalloonCollectible;
import br.lands.dev.engine.api.collectible.type.emotion.EmotionCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class BalloonMenu extends Menu {

    private final HubMember member;

    public BalloonMenu(Player player, HubMember member, Menu last) {
        super(player, "Balões", last, 6, 28);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        List<BalloonCollectible> balloonList = Engine.getCollectibleController().list(CollectibleCategory.BALLOON)
                .stream()
                .map(balloon -> (BalloonCollectible) balloon)
                .toList();

        if (balloonList.isEmpty())
            addErrorButton(22, "§cNão há balões.");
        else {
            page(balloonList, 10, (balloon, slot) -> {

                boolean using = member.isUsingCollectible(balloon),
                        has = member.hasCollectible(balloon.getIdentifier());

                Item icon = has
                        ? balloon.getIcon()
                        : Item.of(Material.STAINED_GLASS_PANE, 14);

                icon.name(((using || !has) ? "§c" : "§a") + balloon.getName())
                        .lore(!has ? "§cVocê não possui acesso." : using ? "§cSelecionada." : "§eClique para usar.")
                        .click(event -> {

                            if (!has || using) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            CollectibleOperator.start(getPlayer(), balloon);

                            getPlayer().sendMessage("§eVocê selecionou o balão §6" + balloon.getName() + "§e!");
                        });

                add(slot, icon);
            });

            add(getTotalSlots() - 4, Item.of(Material.BARRIER, "§cRemover")
                    .click(event -> {

                        Collectible collectible = member.getActiveCollectible(CollectibleCategory.BALLOON);

                        if (collectible == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        CollectibleOperator.unload(getPlayer(), CollectibleCategory.BALLOON);

                        getPlayer().sendMessage("§cO balão §e" + collectible.getName() + "§c foi removido.");
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
