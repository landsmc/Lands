package br.minecraft.nord.engine.profile.metadata;

import lombok.Getter;
import lombok.Setter;
import br.minecraft.nord.engine.profile.metadata.fake.Fake;
import br.minecraft.nord.engine.profile.metadata.group.data.GroupData;
import br.minecraft.nord.engine.profile.metadata.permission.Permission;
import br.minecraft.nord.engine.profile.metadata.route.Route;
import br.minecraft.nord.engine.profile.metadata.skin.SkinData;
import br.minecraft.nord.engine.profile.metadata.tag.data.TagData;
import br.minecraft.nord.engine.profile.metadata.toggle.Toggle;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Getter
@Setter
public class ProfileMetadata {

    private Toggle toggle = new Toggle();

    private GroupData groupData = new GroupData();
    private SkinData skinData = new SkinData();

    private TagData tagData = new TagData();

    private Route route = Route.builder().build();
    private Fake fake = new Fake();

    private final Set<Permission> permissions = new CopyOnWriteArraySet<>();

    private final Map<String, Long> cooldown = new ConcurrentHashMap<>();

    private String address = "127.0.0.1";

    private long lastJoin = System.currentTimeMillis();
    private final long createdAt = System.currentTimeMillis();

    private boolean original = false, online = true;
}
