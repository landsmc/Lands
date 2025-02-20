package net.server.lands.engine.profile.member.type.hub;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.Collectible;
import net.server.lands.engine.api.collectible.CollectibleCategory;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.title.Title;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.type.hub.objects.HubMetadata;
import net.server.lands.engine.profile.member.type.hub.objects.collectible.CollectibleEntry;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class HubMember extends Member {

    private HubMetadata metadata;

    public HubMember(UUID id) {
        super(id);

        this.metadata = new HubMetadata();
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getHubData().update(this, field);
        }
    }

    // Metadata
    public void updateMetadata(HubMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }

    // Metadata: Collectibles
    public List<CollectibleEntry> getCollectibleEntries() {
        return metadata.getCollectibles();
    }

    public List<Collectible> getCollectibles() {
        return Engine.getCollectibleController().list().stream()
                .filter(collectible -> collectible != null && (collectible.isFree() || collectible.hasAccess(getProfile().getGroup().getType())
                        || getCollectibleEntries().stream().anyMatch(entry -> entry.getIdentifier().equalsIgnoreCase(collectible.getIdentifier()))))
                .collect(Collectors.toList());
    }

    public List<Collectible> getCollectibles(CollectibleCategory category) {
        return getCollectibles().stream()
                .filter(collectible -> collectible.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    public List<Collectible> getCollectibles(CollectibleCategory category, CollectibleRarity rarity) {
        return getCollectibles().stream()
                .filter(collectible -> collectible.getCategory().equals(category) && collectible.getRarity().equals(rarity))
                .collect(Collectors.toList());
    }

    public int getTotalCollectibles(CollectibleCategory category, CollectibleRarity rarity) {
        return getCollectibles(category, rarity).size();
    }

    public Collectible getCollectible(String identifier) {
        return Engine.getCollectibleController().of(identifier);
    }

    public boolean hasCollectible(String identifier) {
        return getCollectible(identifier) != null;
    }

    public List<String> getActiveCollectibles() {
        return metadata.getActiveCollectibles();
    }

    public boolean isUsingCollectible(Collectible collectible) {
        return getActiveCollectibles().contains(collectible.getIdentifier());
    }

    public void activateCollectible(Collectible collectible) {
        List<String> list = getActiveCollectibles();

        if (list.contains(collectible.getIdentifier())) return;

        Iterator<String> iterator = list.iterator();

        while (iterator.hasNext()) {
            String id = iterator.next();

            String category = id.split(":")[0];

            if (collectible.getCategory().name().equalsIgnoreCase(category))
                iterator.remove();
        }

        list.add(collectible.getIdentifier());
        updateMetadata(metadata);
    }

    public void removeActiveCollectible(Collectible collectible) {
        getActiveCollectibles().remove(collectible.getIdentifier());
        updateMetadata(metadata);
    }

    public void setCollectible(String identifier) {
        getCollectibleEntries().add(new CollectibleEntry(identifier));
        updateMetadata(metadata);
    }

}
