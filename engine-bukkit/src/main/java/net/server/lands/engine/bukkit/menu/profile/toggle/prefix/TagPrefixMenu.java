package net.server.lands.engine.bukkit.menu.profile.toggle.prefix;

import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.cache.TagCacheLoader;
import net.server.lands.engine.profile.metadata.tag.prefix.TagPrefix;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TagPrefixMenu extends Menu {

    private final Profile profile;

    public TagPrefixMenu(Profile profile, Menu last) {
        super(profile.player(), "Estilo de tag", last, 3);

        this.profile = profile;
    }

    @Override
    public void handle() {
        clear();

        int slot = 10;
        for (TagPrefix prefix : TagPrefix.list()) {
            boolean using = profile.isUsingTagPrefix(prefix);

            Item icon = Item.of(Material.INK_SACK, prefix.getColorId(), (using ? "§c" : "§a") + prefix.getName())
                    .flags(ItemFlag.values());

            if (using)
                icon.enchantment(Enchantment.DURABILITY, 1);

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "",
                    "§7Prévias:"
            ));

            for (Group group : profile.getGroups()) {
                if (group.getType().equals(GroupType.DEFAULT)) continue;

                TagBuilder tag = TagCacheLoader.from(group.getType());

                lore.add(tag.getByPrefix(prefix) + profile.getNickname());
            }

            lore.addAll(Arrays.asList(
                    "",
                    profile.isUsingTagPrefix(prefix) ? "§cSelecionada." : "§eClique para selecionar."
            ));

            addItem(slot, icon.lore(lore)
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

        display();
    }
}
