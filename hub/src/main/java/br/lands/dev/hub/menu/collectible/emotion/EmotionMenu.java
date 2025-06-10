package br.lands.dev.hub.menu.collectible.emotion;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.emotion.EmotionCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class EmotionMenu extends Menu {

    private final HubMember member;

    public EmotionMenu(Player player, HubMember member, Menu last) {
        super(player, "Emoções", last, 6, 28);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        List<EmotionCollectible> emotionList = Engine.getCollectibleController().list(CollectibleCategory.EMOTION)
                .stream()
                .map(emotion -> (EmotionCollectible) emotion)
                .toList();

        if (emotionList.isEmpty())
            addErrorButton(22, "§cNão há emoções.");
        else {
            page(emotionList, 10, (emotion, slot) -> {

                boolean using = member.isUsingCollectible(emotion),
                        has = member.hasCollectible(emotion.getIdentifier());

                Item icon = has
                        ? Item.of(Material.SKULL_ITEM, 3).skullByUrl(emotion.getHeadValue())
                        : Item.of(Material.STAINED_GLASS_PANE, 14);

                icon.name(((using || !has) ? "§c" : "§a") + emotion.getName())
                        .lore(!has ? "§cVocê não possui acesso." : using ? "§cSelecionada." : "§eClique para usar.")
                        .click(event -> {

                            if (!has || using) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            CollectibleOperator.start(getPlayer(), emotion);

                            getPlayer().sendMessage("§eVocê selecionou a emoção §6" + emotion.getName() + "§e!");
                        });

                add(slot, icon);
            });

            add(getTotalSlots() - 4, Item.of(Material.BARRIER, "§cRemover")
                    .click(event -> {

                        Collectible collectible = member.getActiveCollectible(CollectibleCategory.EMOTION);

                        if (collectible == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        CollectibleOperator.unload(getPlayer(), CollectibleCategory.EMOTION);

                        getPlayer().sendMessage("§cA emoção §e" + collectible.getName() + "§c foi removida.");
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
