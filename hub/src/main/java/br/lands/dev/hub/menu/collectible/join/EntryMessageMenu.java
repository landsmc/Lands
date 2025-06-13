package br.lands.dev.hub.menu.collectible.join;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.operator.CollectibleOperator;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.member.type.hub.HubMember;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class EntryMessageMenu extends Menu {

    private final HubMember member;

    public EntryMessageMenu(Player player, HubMember member, Menu last) {
        super(player, "Mensagens de entrada", last, 6, 28);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        Account account = Engine.getAccountController().of(getPlayer().getUniqueId());

        List<JoinCollectible> joinList = Engine.getCollectibleController().list(CollectibleCategory.JOIN)
                .stream()
                .map(join -> (JoinCollectible) join)
                .sorted((a, b) -> {

                    if (a.getName().equalsIgnoreCase("Padrão"))
                        return -1;
                    else if (b.getName().equalsIgnoreCase("Padrão"))
                        return 1;

                    return a.getName().compareTo(b.getName());
                })
                .toList();

        if (joinList.isEmpty())
            addErrorButton(22, "§cNão há mensagens de entrada.");
        else {
            page(joinList, 10, (join, slot) -> {

                boolean using = member.isUsingCollectible(join),
                        has = member.hasCollectible(join.getIdentifier());

                Item icon = has
                        ? join.getIcon().clone()
                        : Item.of(Material.STAINED_GLASS_PANE, 14);

                List<String> lore = new ArrayList<>(List.of(
                        "",
                        "§7Prévia:"
                ));

                lore.addAll(join.toList(account.getColoredName()));

                lore.addAll(List.of(
                        "",
                        !has ? "§cVocê não possui acesso." : using ? "§cSelecionada." : "§eClique para usar."
                ));

                icon.name(((using || !has) ? "§c" : "§a") + join.getName())
                        .lore(lore)
                        .click(event -> {

                            if (!has || using) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            close();
                            sound(MenuSound.DONE);

                            CollectibleOperator.start(getPlayer(), join);

                            getPlayer().sendMessage("§eVocê selecionou a mensagem de entrada §6" + join.getName() + "§e!");
                        });

                add(slot, icon);
            });

            add(getTotalSlots() - 4, Item.of(Material.BARRIER, "§cRemover")
                    .click(event -> {

                        Collectible collectible = member.getActiveCollectible(CollectibleCategory.JOIN);

                        if (collectible == null) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        CollectibleOperator.unload(getPlayer(), CollectibleCategory.JOIN);

                        getPlayer().sendMessage("§cA mensagem de entrada §e" + collectible.getName() + "§c foi removida.");
                    }));
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
