package br.lands.dev.engine.api.title;

import lombok.Builder;
import lombok.Getter;
import br.lands.dev.engine.api.packet.PacketBuilder;
import br.lands.dev.engine.api.packet.cache.PacketCacheLoader;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;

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

    public boolean has(Account account) {
        if (isFree()) return true;

        if (!account.hasPermission(getPermission()) && !account.hasGroup(GroupType.ADMIN)) return false;

        return account.hasGroup(group);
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
