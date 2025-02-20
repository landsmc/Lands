package net.server.lands.engine.api.collectible.type.banner.list;

import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.collectible.type.banner.BannerCollectible;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;

import java.util.ArrayList;

public class MojangBanner extends BannerCollectible {

    public MojangBanner() {
        super("Mojang", CollectibleRarity.COMUM, DyeColor.RED, new ArrayList<>(), 1726526700284L);

        setPatterns(new Pattern(DyeColor.WHITE, PatternType.MOJANG));
    }
}
