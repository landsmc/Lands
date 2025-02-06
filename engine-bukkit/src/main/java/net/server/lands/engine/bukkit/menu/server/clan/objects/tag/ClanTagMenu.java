package net.server.lands.engine.bukkit.menu.server.clan.objects.tag;

import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.tag.ClanTag;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import net.server.lands.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import net.server.lands.engine.api.clan.metadata.tag.enums.ClanTagCategory;
import net.server.lands.engine.api.clan.metadata.tag.enums.ClanTagStyle;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.event.list.clan.ClanTagChangeEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ClanTagMenu extends Menu {

    private final Clan clan;

    public ClanTagMenu(Player player, Clan clan, Menu last) {
        super(player, "Tag - " + clan.getName(), last, 6, 14);

        this.clan = clan;
    }

    @Override
    public void handle() {
        clear();

        List<ClanTagBuilder> tagList = ClanTagCacheLoader.list(tag -> !tag.isCategory(ClanTagCategory.PLAYER))
                .stream()
                .sorted(Comparator.comparing(ClanTagBuilder::getName))
                .collect(Collectors.toList());

        if (tagList.isEmpty())
            addErrorButton("§cNão há tags disponíveis.");
        else {

            ClanTag info = clan.getClanTag();

            buildPageItems(tagList, 10, (tag, slot) -> {
                boolean has = info.hasTag(tag),
                        selected = clan.isUsingClanTag(tag.id());

                List<String> lore = new ArrayList<>(tag.getLore());

                lore.addAll(Arrays.asList(
                        "",
                        "§7Prévia:",
                        " " + tag.getColor() + "[" + clan.getTag() + "]",
                        "",
                        selected ? "§cSelecionada." : has ? "§eClique para selecionar." : "§cNão possui."
                ));

                addItem(slot, Item.of(Material.PAPER, tag.getColoredName(), lore)
                        .click(event -> {

                            if (selected || !has) {
                                sound(MenuSound.ERROR);
                                return;
                            }

                            sound(MenuSound.DONE);

                            clan.setClanTag(tag);

                            new ClanTagChangeEvent(clan, clan.getClanTagBuilder(), tag).call();

                            getPlayer().sendMessage("§aA tag " + tag.getColoredName() + "§a foi selecionada para o seu clã.");

                            handle();
                        }));
            });

            addItem(31, buildStyle());
        }

        if (isReturnable())
            addBackButton();
        else
            addCloseButton();

        display();
    }

    protected Item buildStyle() {
        ClanTagStyle style = clan.getStyle();

        List<String> lore = new ArrayList<>(style.getLore());

        lore.addAll(Arrays.asList(
                "",
                "§eClique para alternar."
        ));

        return Item.of(Material.ANVIL, "§aEstilo: " + style.getName(), lore)
                .click(event -> {
                    ClanTagStyle next = style.next();

                    clan.setStyle(next);

                    new ClanTagChangeEvent(clan, clan.getClanTagBuilder(), clan.getClanTagBuilder()).call();

                    sound(MenuSound.DONE);
                    handle();
                });
    }
}
