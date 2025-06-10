package br.lands.dev.hub.menu.collectible.artifact;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.artifact.ArtifactCollectible;
import br.lands.dev.engine.api.collectible.type.emotion.EmotionCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class ArtifactMenu extends Menu {

    private final HubMember member;

    public ArtifactMenu(Player player, HubMember member, Menu last) {
        super(player, "Emoções", last, 6, 28);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        List<ArtifactCollectible> artifactList = Engine.getCollectibleController().list(CollectibleCategory.ARTIFACT)
                .stream()
                .map(artifact -> (ArtifactCollectible) artifact)
                .toList();

        if (artifactList.isEmpty())
            addErrorButton(22, "§cNão há artefatos.");
        else {
            page(artifactList, 10, (artifact, slot) -> {

                boolean using = member.isUsingCollectible(artifact),
                        has = member.hasCollectible(artifact.getIdentifier());

                Item icon = has
                        ? artifact.getIcon()
                        : Item.of(Material.STAINED_GLASS_PANE, 14);

                icon.name(((using || !has) ? "§c" : "§a") + artifact.getName())
                        .lore(!has ? "§cVocê não possui acesso." : using ? "§cSelecionada." : "§eClique para usar.")
                        .click(event -> {

                            if (!has || using) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            CollectibleOperator.start(getPlayer(), artifact);

                            getPlayer().sendMessage("§eVocê selecionou o artefato §6" + artifact.getName() + "§e!");
                        });

                add(slot, icon);
            });

            add(getTotalSlots() - 4, Item.of(Material.BARRIER, "§cRemover")
                    .click(event -> {

                        Collectible collectible = member.getActiveCollectible(CollectibleCategory.ARTIFACT);

                        if (collectible == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        CollectibleOperator.unload(getPlayer(), CollectibleCategory.ARTIFACT);

                        getPlayer().sendMessage("§cO artefato §e" + collectible.getName() + "§c foi removido.");
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
