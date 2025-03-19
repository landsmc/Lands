package net.server.lands.engine.profile.metadata;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.profile.metadata.block.Block;
import net.server.lands.engine.profile.metadata.clan.ClanInfo;
import net.server.lands.engine.profile.metadata.fake.Fake;
import net.server.lands.engine.profile.metadata.friend.info.FriendInfo;
import net.server.lands.engine.profile.metadata.group.data.GroupData;
import net.server.lands.engine.profile.metadata.medal.MedalData;
import net.server.lands.engine.profile.metadata.permission.Permission;
import net.server.lands.engine.profile.metadata.route.Route;
import net.server.lands.engine.profile.metadata.skin.SkinData;
import net.server.lands.engine.profile.metadata.tag.data.TagData;
import net.server.lands.engine.profile.metadata.toggle.Toggle;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Getter
@Setter
public class ProfileMetadata {

    private Route route = Route.builder().build();

    private Toggle toggle = new Toggle();

    private GroupData groupData = new GroupData();
    private SkinData skinData = new SkinData();

    private TagData tagData = new TagData();
    private MedalData medalData = new MedalData();

    private ClanInfo clanInfo = new ClanInfo();
    private FriendInfo friendInfo = new FriendInfo();

    private Fake fake = new Fake();

    private final Set<Block> blocks = new HashSet<>();

    private final Set<Permission> permissions = new CopyOnWriteArraySet<>();

    private final Set<String> packets = new LinkedHashSet<>();

    private final Map<String, Long> cooldown = new ConcurrentHashMap<>();

    private UUID lastMessage = Constant.CONSOLE_ID;

    private String address = "127.0.0.1", partyId = "";

    private long lastJoin = System.currentTimeMillis();
    private final long createdAt = System.currentTimeMillis();

    private boolean original = false, online = true;
}
