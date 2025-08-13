package br.lands.dev.engine.api.collectible.type.banner.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.banner.BannerCollectible;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;

import java.util.ArrayList;

public class MojangBanner extends BannerCollectible {

    public MojangBanner() {
        super("Mojang", CollectibleRarity.COMUM, DyeColor.RED, GroupType.APEX, 1726526700284L);

        setPatterns(new Pattern(DyeColor.WHITE, PatternType.MOJANG));
    }
}
