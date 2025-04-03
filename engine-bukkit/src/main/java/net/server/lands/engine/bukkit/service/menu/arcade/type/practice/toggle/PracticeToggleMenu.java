package net.server.lands.engine.bukkit.service.menu.arcade.type.practice.toggle;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.profile.member.type.practice.objects.toggle.PracticeToggle;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class PracticeToggleMenu extends Menu {

    private final PracticeMember member;

    public PracticeToggleMenu(Player player, PracticeMember member, Menu last) {
        super(player, "Preferências do " + ServerType.PRACTICE.getName(), last, 4);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        PracticeToggle toggle = member.getToggle();

        add(2, 4, Item.of(Material.FIREWORK, getColorByToggle(toggle.isAutoMatchEnabled()) + "Partidas automáticas",
                "§7Ao fim de uma partida,",
                "§7você será automaticamente movido para outra.",
                "",
                "§eClique para trocar.")
                .click(event -> {
                    toggle.setAutoMatchEnabled(!toggle.isAutoMatchEnabled());
                    member.setToggle(toggle);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        add(3, 4, toggleButton(toggle.isAutoMatchEnabled(), "Partidas automáticas")
                .click(event -> {
                    toggle.setAutoMatchEnabled(!toggle.isAutoMatchEnabled());
                    member.setToggle(toggle);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        add(2, 6, Item.of(Material.COMPASS, getColorByToggle(toggle.isSpectatorEnabled()) + "Espectadores",
                "§7Permita que outros jogadores",
                "§7vejam as suas partidas.",
                "",
                "§eClique para trocar.")
                .click(event -> {
                    toggle.setSpectatorEnabled(!toggle.isSpectatorEnabled());
                    member.setToggle(toggle);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        add(3, 6, toggleButton(toggle.isSpectatorEnabled(), "Espectadores")
                .click(event -> {
                    toggle.setSpectatorEnabled(!toggle.isSpectatorEnabled());
                    member.setToggle(toggle);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        addBackButtons();

        show();
    }
}
