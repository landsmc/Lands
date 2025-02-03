package net.server.lands.engine.api.clan.metadata.tag.builder;

import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import lombok.Builder;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

@Getter
@Builder
public class ClanTagBuilder {

    private final String name;
    private final ChatColor color;

    @Builder.Default
    private final GroupType group = GroupType.DEFAULT;

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    @Builder.Default
    private final boolean free = true;

    public String id() {
        return name.toUpperCase();
    }

    public String getPermission() {
        return "clan.tag." + name.toLowerCase();
    }

    public boolean has(Profile profile) {
        if (isFree()) return true;

        return profile.hasPermission(getPermission()) || profile.hasGroup(group);
    }
}
