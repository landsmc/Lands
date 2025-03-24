package net.server.lands.authentication.menu;

import net.server.lands.authentication.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class CaptchaMenu extends Menu {

    public CaptchaMenu(Player player) {
        super(player, "Clique no ícone Azul", 3);
    }

    @Override
    public void build() {
        clear();

        User user = (User) User.of(getPlayer().getUniqueId());

        for (int i = 0; i < getTotalSlots(); i++)
            add(i, Item.of(Material.SKULL_ITEM, 3, " ")
                    .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTIwZmNhNzM4ZjIwYjM3ZDQ0OWI1NGFjOTlhZDZjNDlmYzllYjdkMzVmZjQzYmIwNDg1MjJhZTc4NTBkZjZmNCJ9fX0=")
                    .click(event -> {
                        sound(MenuSound.ERROR);

                        user.setTotalAttempts(user.getTotalAttempts() - 1);

                        if (user.getTotalAttempts() == 0)
                            getPlayer().kickPlayer(Constant.SERVER_TITLE + "\n\n§cVocê falhou a verificação."
                                    + "\n§cTente entrar novamente mais tarde!"
                                    + "\n\n§cEm caso de problemas, contate: §e" + Constant.SERVER_DISCORD);
                    }));

        add(Engine.getRandom().nextInt(getTotalSlots()), Item.of(Material.SKULL_ITEM, 3, " ")
                .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjEwZTM3NGNkYzJiYTk1YmI3MmYxYTAzNmM3N2RhMzUwOTkzNWExYWJkMjRiNjhjNmIzNTkxNjkwYjEwM2ZlZCJ9fX0=")
                .click(event -> {
                    user.setCaptcha(false);
                    user.resetTime();

                    if (user.getTotalAttempts() < 3)
                        user.setTotalAttempts(3);

                    close();
                    sound(MenuSound.SUCCESS);
                }));

        show();
    }
}