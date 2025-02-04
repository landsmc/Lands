package net.server.lands.engine.api.skin.library.collection;

import lombok.Builder;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.skin.library.SkinLibrary;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class SkinCollection {

    private final String name;
    @Builder.Default
    private final ChatColor color = ChatColor.WHITE;

    @Builder.Default
    private final List<SkinLibrary> skins = new ArrayList<>();

    @Builder.Default
    private final long createdAt = System.currentTimeMillis();

    public String getColoredName() {
        return color + name;
    }
}
