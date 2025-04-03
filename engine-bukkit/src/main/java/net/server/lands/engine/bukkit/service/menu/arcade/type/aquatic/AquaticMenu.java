package net.server.lands.engine.bukkit.service.menu.arcade.type.aquatic;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.service.menu.arcade.type.aquatic.level.AquaticLevelMenu;
import net.server.lands.engine.bukkit.service.menu.profile.stats.StatsViewMenu;
import net.server.lands.engine.profile.member.objects.arcade.level.ArcadeLevel;
import net.server.lands.engine.profile.member.type.aquatic.AquaticMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

public class AquaticMenu extends Menu {

    private final AquaticMember member;

    public AquaticMenu(Player player) {
        super(player, "Menu do " + ServerType.AQUATIC.getName(), 3);

        this.member = (AquaticMember) Engine.getMemberController().of(player.getUniqueId(), ServerType.AQUATIC);
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton(13, "§cErro ao carregar as informações...");
        else {
            add(2, 4, Item.of(Material.PAPER, "§aEstatísticas",
                            "§7Veja o seu desempenho",
                            "§7nas partidas.",
                            "",
                            "§eClique para ver mais.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new StatsViewMenu(getPlayer(), getPlayer().getUniqueId(), ServerType.AQUATIC, this).build();
                    }));

            add(2, 6, handleLevelItem());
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
                    new AquaticLevelMenu(getPlayer(), member, this).build();
                });
    }
}
