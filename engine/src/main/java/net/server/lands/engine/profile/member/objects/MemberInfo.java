package net.server.lands.engine.profile.member.objects;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;
import net.server.lands.engine.profile.member.objects.arcade.level.ArcadeLevel;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.elo.Elo;

import java.util.*;

@Getter
@Setter
public class MemberInfo {

    private final Map<String, ArcadeMenuData> arcadeMenus = Collections.synchronizedMap(new HashMap<>());

    private final Map<String, ArcadeLevel> levels = Collections.synchronizedMap(new HashMap<>());
    private final Map<ArcadeType, ArcadeStats> arcadeStats = Collections.synchronizedMap(new HashMap<>());

    private Elo elo = Elo.NONE;

    private int coins = 0, eloXp = 0, levelXp = 0, level = 0;

    private ArcadeType levelToShow = ArcadeType.NONE;

    private final long createdAt = System.currentTimeMillis();
}
