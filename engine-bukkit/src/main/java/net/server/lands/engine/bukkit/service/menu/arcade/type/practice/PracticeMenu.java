package net.server.lands.engine.bukkit.service.menu.arcade.type.practice;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.service.menu.arcade.edit.ArcadeEditSelectorMenu;
import net.server.lands.engine.bukkit.service.menu.arcade.type.practice.level.PracticeLevelMenu;
import net.server.lands.engine.bukkit.service.menu.arcade.type.practice.toggle.PracticeToggleMenu;
import net.server.lands.engine.bukkit.service.menu.profile.stats.StatsViewMenu;
import net.server.lands.engine.profile.member.objects.arcade.level.ArcadeLevel;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

public class PracticeMenu extends Menu {

    private final PracticeMember member;

    public PracticeMenu(Player player) {
        super(player, "Menu do " + ServerType.PRACTICE.getName(), 3);

        this.member = (PracticeMember) Engine.getMemberController().of(player.getUniqueId(), ServerType.PRACTICE);
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton(13, "§cErro ao carregar as informações...");
        else {

            add(2, 2, Item.of(Material.ANVIL, "§aEditar inventários",
                            "§7Customize os inventários",
                            "§7dos jogos disponíveis.",
                            "",
                            "§eClique para editar.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new ArcadeEditSelectorMenu(getPlayer(), ServerType.PRACTICE).build();
                    }));

            add(2, 4, Item.of(Material.DIODE, "§aPreferências",
                            "§7Customize as preferências",
                            "§7das suas partidas.",
                            "",
                            "§eClique para configurar.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new PracticeToggleMenu(getPlayer(), member, this).build();
                    }));

            add(2, 6, Item.of(Material.PAPER, "§aEstatísticas",
                            "§7Veja o seu desempenho",
                            "§7nas partidas.",
                            "",
                            "§eClique para ver mais.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new StatsViewMenu(getPlayer(), getPlayer().getUniqueId(), ServerType.PRACTICE, this).build();
                    }));

            add(2, 8, handleLevelItem());
        }

        addCloseButton();

        show();
    }

    protected Item handleLevelItem() {
        Item item = Item.of(Material.BREWING_STAND_ITEM, "§aNíveis");

        List<String> lore = new ArrayList<>(Collections.singletonList(""));

        List<Map.Entry<String, ArcadeLevel>> highLevels = member.getHighLevels(3);

        int index = 1;
        for (Map.Entry<String, ArcadeLevel> entry : highLevels) {
            ArcadeType arcade = ArcadeType.fromName(entry.getKey());

            if (arcade == null) continue;

            lore.add(Util.getTopColorByIndex(index) + index + "º " + arcade.getName() + ": " + member.getLevelId(arcade));
            index++;
        }

        lore.addAll(Arrays.asList("",
                "§eClique para saber mais."));

        return item
                .lore(lore)
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new PracticeLevelMenu(getPlayer(), member, this).build();
                });
    }
}
