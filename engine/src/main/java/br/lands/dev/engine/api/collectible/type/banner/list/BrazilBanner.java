package br.lands.dev.engine.api.collectible.type.banner.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.banner.BannerCollectible;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;

import java.util.ArrayList;

public class BrazilBanner extends BannerCollectible {

    public BrazilBanner() {
        super("Brasil", CollectibleRarity.COMUM, DyeColor.LIME, GroupType.APEX, 1726526700284L);

        setPatterns(new Pattern(DyeColor.YELLOW, PatternType.RHOMBUS_MIDDLE),
                new Pattern(DyeColor.BLUE, PatternType.CIRCLE_MIDDLE));
    }
}
