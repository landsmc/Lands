package net.server.lands.hub.architect.type.bedwars.menu;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class BedRankedMenu extends Menu {

    private final User user;

    public BedRankedMenu(Player player) {
        super(player, "Jogar Ranked", 3);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        Profile profile = user.getProfile();

        ArcadeType[] arcades = new ArcadeType[]{
                ArcadeType.BEDWARS_RANKED_SOLO, ArcadeType.BEDWARS_RANKED_DUO,
                ArcadeType.BEDWARS_RANKED_TRIO, ArcadeType.BEDWARS_RANKED_QUARTET};

        int i = 10;
        for (ArcadeType arcade : arcades) {

            Slot slot = arcade.getSlot();

            int onlinePlayers = Engine.getArcadeData().getCurrentPlayers(RoomType.RANKED, arcade);

            add(i, Item.of(Material.BED, "§aRanked (" + slot.getName() + ")",
                            "§7" + Util.formatNumber(onlinePlayers) + " jogando agora.",
                            "",
                            "§eClique para jogar!")
                    .amount(slot.ordinal())
                    .click(event -> {
                        close();
                        sound(MenuSound.DONE);

                        profile.redirectTo(arcade, RoomType.RANKED);
                    }));

            i += 2;
        }

        show();
    }
}
