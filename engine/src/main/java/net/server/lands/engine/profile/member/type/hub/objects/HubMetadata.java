package net.server.lands.engine.profile.member.type.hub.objects;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.profile.member.type.hub.objects.collectible.CollectibleEntry;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class HubMetadata {

    // Collectibles
    private final List<CollectibleEntry> collectibles = new ArrayList<>();
    private final List<String> activeCollectibles = new ArrayList<>();
}
