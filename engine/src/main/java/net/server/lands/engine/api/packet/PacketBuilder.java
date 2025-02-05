package net.server.lands.engine.api.packet;

import lombok.Builder;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.packet.benefits.PacketBenefits;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
public class PacketBuilder {

    private final String id, name;
    private final ChatColor color;

    @Builder.Default
    private final List<String> lore = new ArrayList<>();

    @Builder.Default
    private final PacketBenefits benefits = new PacketBenefits(new ArrayList<>(), new ArrayList<>());

    @Builder.Default
    private final int price = 0;

    @Builder.Default
    private final boolean free = false;

    @Builder.Default
    private final long createdAt = -1L;

    public String id() {
        return "#" + getId();
    }

    public String getColoredName() {
        return color + name;
    }
}
