package br.lands.dev.engine.api.collectible.type.banner.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.banner.BannerCollectible;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;

import java.util.ArrayList;

public class DerpBanner extends BannerCollectible {

    public DerpBanner() {
        super("Derp", CollectibleRarity.EPIC, DyeColor.BLACK, GroupType.APEX, 1726526700284L);

        setPatterns(new Pattern(DyeColor.WHITE, PatternType.RHOMBUS_MIDDLE),
                new Pattern(DyeColor.BLACK, PatternType.FLOWER),
                new Pattern(DyeColor.BLACK, PatternType.BRICKS),
                new Pattern(DyeColor.BLACK, PatternType.MOJANG),
                new Pattern(DyeColor.BLACK, PatternType.STRIPE_BOTTOM),
                new Pattern(DyeColor.BLACK, PatternType.MOJANG),
                new Pattern(DyeColor.BLACK, PatternType.BRICKS),
                new Pattern(DyeColor.BLACK, PatternType.FLOWER),
                new Pattern(DyeColor.BLACK, PatternType.FLOWER),
                new Pattern(DyeColor.BLACK, PatternType.MOJANG),
                new Pattern(DyeColor.BLACK, PatternType.BRICKS),
                new Pattern(DyeColor.BLACK, PatternType.TRIANGLE_TOP));
    }
}
