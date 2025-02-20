package net.server.lands.engine.api.title;

import lombok.Builder;
import lombok.Getter;
import net.server.lands.engine.api.packet.PacketBuilder;
import net.server.lands.engine.api.packet.cache.PacketCacheLoader;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;

@Getter
@Builder
public class Title {

    private final String name, text;

    @Builder.Default
    private final GroupType group = GroupType.DEFAULT;

    @Builder.Default
    private final String packet = "";

    @Builder.Default
    private final int price = 0;

    @Builder.Default
    private final boolean free = false;

    @Builder.Default
    private final long createdAt = -1;

    public static Title empty() {
        return Title.builder().name("Vázio").text("...").build();
    }

    public boolean isEmpty() {
        return name.equalsIgnoreCase("Vázio");
    }

    public String id() {
        return name.toUpperCase();
    }

    public boolean has(Profile profile) {
        if (isFree()) return true;

        if (!profile.hasPermission(getPermission()) && !profile.hasGroup(GroupType.ADMIN)) return false;

        return profile.hasGroup(group);
    }

    public PacketBuilder getPacket() {
        return PacketCacheLoader.fromNameOrId(this.packet);
    }

    public boolean hasPacket() {
        return getPacket() != null;
    }

    public String getPermission() {
        return "title." + name.toLowerCase();
    }
}
