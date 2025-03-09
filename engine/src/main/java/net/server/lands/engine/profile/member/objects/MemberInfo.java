package net.server.lands.engine.profile.member.objects;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class MemberInfo {

    private final Map<String, ArcadeMenuData> arcadeMenus = Collections.synchronizedMap(new HashMap<>());

    private int coins = 0;

    private final long createdAt = System.currentTimeMillis();
}
