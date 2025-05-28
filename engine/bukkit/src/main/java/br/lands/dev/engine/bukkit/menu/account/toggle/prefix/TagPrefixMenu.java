package br.lands.dev.engine.bukkit.menu.account.toggle.prefix;

import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.Group;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.cache.TagCacheLoader;
import br.lands.dev.engine.account.metadata.tag.prefix.TagPrefix;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TagPrefixMenu extends Menu {

    private final Account account;

    public TagPrefixMenu(Account account, Menu last) {
        super(account.player(), "Estilo de tag", last, 3);

        this.account = account;
    }

    @Override
    public void build() {
        clear();

        int slot = 10;
        for (TagPrefix prefix : TagPrefix.list()) {
            boolean using = account.isUsingTagPrefix(prefix);

            Item icon = Item.of(Material.INK_SACK, prefix.getColorId(), (using ? "§c" : "§a") + prefix.getName())
                    .flags(ItemFlag.values());

            if (using)
                icon.enchantment(Enchantment.DURABILITY, 1);

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "",
                    "§7Prévias:"
            ));

            for (Group group : account.getGroups()) {
                if (group.getType().equals(GroupType.DEFAULT)) continue;

                TagBuilder tag = TagCacheLoader.find(group.getType());

                lore.add(tag.getByPrefix(prefix) + account.getNickname());
            }

            lore.addAll(Arrays.asList(
                    "",
                    account.isUsingTagPrefix(prefix) ? "§cSelecionada." : "§eClique para selecionar."
            ));

            add(slot, icon.lore(lore)
                    .click(event -> {
                        if (using) {
                            sound(MenuSound.ERROR);
                            return;
                        }

                        close();
                        sound(MenuSound.DONE);

                        getPlayer().performCommand("prefixtype " + prefix.name());
                    }));

            slot++;
        }

        addBackButtons();

        show();
    }
}
