package br.lands.dev.engine.account.metadata;

import br.lands.dev.engine.account.metadata.discord.Discord;
import br.lands.dev.engine.account.metadata.title.TitleData;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.account.metadata.block.Block;
import br.lands.dev.engine.account.metadata.clan.ClanInfo;
import br.lands.dev.engine.account.metadata.fake.Fake;
import br.lands.dev.engine.account.metadata.friend.info.FriendInfo;
import br.lands.dev.engine.account.metadata.group.data.GroupData;
import br.lands.dev.engine.account.metadata.medal.MedalData;
import br.lands.dev.engine.account.metadata.permission.Permission;
import br.lands.dev.engine.account.metadata.route.Route;
import br.lands.dev.engine.account.metadata.skin.SkinData;
import br.lands.dev.engine.account.metadata.tag.data.TagData;
import br.lands.dev.engine.account.metadata.toggle.Toggle;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Getter
@Setter
public class AccountMetadata {

    private Route route = Route.builder().build();

    private Toggle toggle = new Toggle();

    private GroupData groupData = new GroupData();
    private SkinData skinData = new SkinData();

    private TagData tagData = new TagData();
    private MedalData medalData = new MedalData();

    private TitleData titleData = new TitleData();

    private ClanInfo clanInfo = new ClanInfo();
    private FriendInfo friendInfo = new FriendInfo();

    private Fake fake = new Fake();
    private Discord discord = Discord.builder().build();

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
