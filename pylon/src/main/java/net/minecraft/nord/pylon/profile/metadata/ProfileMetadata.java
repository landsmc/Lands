package net.minecraft.nord.pylon.profile.metadata;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.profile.metadata.fake.Fake;
import net.minecraft.nord.pylon.profile.metadata.group.data.GroupData;
import net.minecraft.nord.pylon.profile.metadata.permission.Permission;
import net.minecraft.nord.pylon.profile.metadata.route.Route;
import net.minecraft.nord.pylon.profile.metadata.skin.SkinData;
import net.minecraft.nord.pylon.profile.metadata.tag.data.TagData;
import net.minecraft.nord.pylon.profile.metadata.toggle.Toggle;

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
