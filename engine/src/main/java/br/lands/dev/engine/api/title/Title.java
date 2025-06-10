package br.lands.dev.engine.api.title;

import br.lands.dev.engine.api.title.cache.TitleCacheLoader;
import br.lands.dev.engine.api.title.render.TitleRender;
import br.lands.dev.engine.util.Util;
import lombok.Builder;
import lombok.Getter;
import br.lands.dev.engine.api.packet.PacketBuilder;
import br.lands.dev.engine.api.packet.cache.PacketCacheLoader;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import net.md_5.bungee.api.ChatColor;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class Title {

    private final String name, text;

    @Builder.Default
    private final List<String> aliases = new ArrayList<>();

    @Builder.Default
    private final ChatColor color = ChatColor.WHITE;

    @Builder.Default
    private final GroupType group = GroupType.DEFAULT;

    @Builder.Default
    private final String packet = "";

    @Builder.Default
    private final int price = 0;

    @Builder.Default
    private final boolean free = false, updatable = false;

    @Builder.Default
    private final long createdAt = -1;

    public static Title empty() {
        return Title.builder()
                .name("Nenhum")
                .aliases(List.of("none", "nenhum", "nenhuma", "#", "tirar"))
                .text("")
                .build();
    }

    public boolean isEmpty() {
        return name.equalsIgnoreCase("Nenhum");
    }

    public String id() {
        return name.toUpperCase();
    }

    public String getText(Account account) {
        TitleRender render = TitleCacheLoader.getRender(name);

        String text = getText();

        if (render != null)
            text = render.render(account, this);

        return Util.color(text);
    }

    public String getColoredName() {
        return color + name;
    }

    public boolean isFree() {
        if (group != GroupType.DEFAULT) return false;

        return free || price <= 0;
    }

    public boolean has(Account account) {
        if (isFree()) return true;

        if (!account.hasPermission(getPermission()) && !account.hasGroup(GroupType.ADMIN)) return false;

        return account.hasGroup(group);
    }

    public PacketBuilder getPacket() {
        return PacketCacheLoader.fromNameOrId(this.packet);
    }

    public String getPermission() {
        return "title." + name.toLowerCase();
    }
}
