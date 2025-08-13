package br.lands.dev.engine.member.type.hub;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.collectible.Collectible;
import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.member.Member;
import br.lands.dev.engine.member.type.hub.objects.HubMetadata;
import br.lands.dev.engine.member.type.hub.objects.collectible.CollectibleEntry;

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

    public int getTotalCollectibles(CollectibleCategory category) {
        return getCollectibles(category).size();
    }

    public Collectible getCollectible(String identifier) {
        return Engine.getCollectibleController().of(identifier);
    }

    public boolean hasCollectible(String identifier) {
        Collectible collectible = getCollectible(identifier);
        Account account = Engine.getAccountController().of(getId());
        return account != null && collectible != null && (collectible.getGroupToUse() == null || account.hasGroup(collectible.getGroupToUse()));
    }

    public List<String> getActiveCollectibles() {
        return metadata.getActiveCollectibles();
    }

    public boolean isUsingCollectible(Collectible collectible) {
        return getActiveCollectibles().contains(collectible.getIdentifier());
    }

    public Collectible getActiveCollectible(CollectibleCategory category) {
        return getActiveCollectibles()
                .stream()
                .filter(id -> {
                    Collectible collectible = getCollectible(id);

                    return collectible != null && collectible.getCategory().equals(category);
                })
                .map(this::getCollectible)
                .findFirst()
                .orElse(null);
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
