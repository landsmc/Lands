package br.lands.dev.engine.api.clan.metadata.tag.builder;

import br.lands.dev.engine.api.clan.metadata.tag.enums.ClanTagCategory;
import br.lands.dev.engine.api.packet.PacketBuilder;
import br.lands.dev.engine.api.packet.cache.PacketCacheLoader;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import lombok.Builder;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class ClanTagBuilder {

    private final String name;
    private final ChatColor color;

    @Builder.Default
    private final GroupType group = GroupType.DEFAULT;

    @Builder.Default
    private final ClanTagCategory category = ClanTagCategory.ALL;

    @Builder.Default
    private final String packet = "";

    @Builder.Default
    private final List<String> lore = new ArrayList<>();

    @Builder.Default
    private final boolean free = false;

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    public static ClanTagBuilder normal() {
        return ClanTagBuilder.builder()
                .name("Padrão")
                .color(ChatColor.DARK_GRAY)
                .free(true)
                .createdAt(-1)
                .build();
    }

    public String id() {
        return name.toUpperCase();
    }

    public String getColoredName() {
        return color + name;
    }

    public String getPermission() {
        return "clan.tag." + name.toLowerCase();
    }

    public PacketBuilder getPacket() {
        return PacketCacheLoader.fromNameOrId(this.packet);
    }

    public boolean hasPacket() {
        return getPacket() != null;
    }

    public boolean isCategory(ClanTagCategory category) {
        return this.category.equals(category);
    }

    public boolean has(Account account) {
        if (isFree()) return true;

        if (account.hasPermission(getPermission())) return true;

        return account.hasGroup(group);
    }
}
