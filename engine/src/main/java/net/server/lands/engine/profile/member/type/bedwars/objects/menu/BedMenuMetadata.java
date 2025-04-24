package net.server.lands.engine.profile.member.type.bedwars.objects.menu;

import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.item.BedItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.type.BedMenuType;

import java.util.ArrayList;
import java.util.List;

@Getter
public class BedMenuMetadata extends ArcadeMenuData {

    private final BedMenuType type;

    private final List<BedItem> itemList = new ArrayList<>();

    public BedMenuMetadata(BedMenuType type) {
        super(ArcadeType.NONE);

        this.type = type;
    }

    public boolean hasItem(String name) {
        return itemList.stream().anyMatch(item -> item.getName().equalsIgnoreCase(name));
    }
}
