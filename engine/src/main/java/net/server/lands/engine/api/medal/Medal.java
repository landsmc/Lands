package net.server.lands.engine.api.medal;

import lombok.Builder;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.packet.PacketBuilder;
import net.server.lands.engine.api.packet.cache.PacketCacheLoader;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.engine.profile.metadata.group.type.GroupType;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Builder
public class Medal {

    private final String name, symbol;
    private final ChatColor color;

    @Builder.Default
    private final GroupType group = GroupType.DEFAULT;

    @Builder.Default
    private final Set<GroupType> onlyGroups = new HashSet<>();

    @Builder.Default
    private final String packet = "";

    @Builder.Default
    private final int price = 0;

    @Builder.Default
    private final boolean free = false;

    @Builder.Default
    private final boolean bold = false;

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    public static Medal none() {
        return Medal.builder()
                .name("Nenhuma")
                .symbol("")
                .color(ChatColor.GRAY)
                .free(true)
                .build();
    }

    public boolean isNone() {
        return name.equalsIgnoreCase(none().getName());
    }

    public String id() {
        return name.toUpperCase();
    }

    public boolean has(Profile profile) {
        if (isFree()) return true;

        // CEOs possuem todas as medalhas liberadas
        if (profile.hasGroup(GroupType.CEO)) return true;

        if (group != GroupType.DEFAULT && (profile.hasGroup(group) || profile.hasGroup(GroupType.ADMIN)))
            return true;

        Set<GroupType> types = profile.getGroups().stream().map(Group::getType).collect(Collectors.toSet());

        if (!onlyGroups.isEmpty() && (types.stream().anyMatch(onlyGroups::contains) || profile.hasGroup(GroupType.ADMIN)))
            return true;

        return profile.hasPermission(getPermission());
    }

    public PacketBuilder getPacket() {
        return PacketCacheLoader.fromNameOrId(this.packet);
    }

    public boolean hasPacket() {
        return getPacket() != null;
    }

    public String getPermission() {
        return "medal." + name.toLowerCase();
    }

    public String getColoredName() {
        return color + name;
    }

    public String getColoredSymbol() {
        return color + (bold ? ChatColor.BOLD.toString() : "") + (symbol == null || symbol.isEmpty() ? name : symbol);
    }

    public String getFullName() {
        return getColoredSymbol() + " " + name;
    }
}
