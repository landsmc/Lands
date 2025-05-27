package br.lands.dev.engine.member.type.bedwars.objects.metadata;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.member.type.bedwars.objects.menu.BedMenuMetadata;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.profile.ProfileType;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.share.ShareType;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.stats.BedStats;

import java.util.*;

@Getter
@Setter
public class BedMetadata {

    private ProfileType profile = ProfileType.NORMAL;
    private ShareType share = ShareType.DEFAULT;

    private boolean tntTimerEnabled = true, showRank = true, showBar = true;

    private final List<BedStats> statsList = new ArrayList<>();
    private List<BedMenuMetadata> menus = new ArrayList<>();

    private final Map<BedCollectibleType, String> collectibles = new HashMap<>();
}
