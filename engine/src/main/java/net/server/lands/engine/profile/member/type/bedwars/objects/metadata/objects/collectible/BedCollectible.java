package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import net.server.lands.engine.profile.metadata.group.type.GroupType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class BedCollectible {

    private final BedCollectibleType type;
    private final CollectibleRarity rarity;

    private final String name;
    private final Item icon;

    private final List<String> lore = new ArrayList<>();
    private final List<GroupType> ranks = new ArrayList<>();

    private final long createdAt;

    public void setLore(String... lore) {
        this.lore.addAll(Arrays.asList(lore));
    }

    public void setRanks(GroupType... ranks) {
        this.ranks.addAll(Arrays.asList(ranks));
    }

    public boolean equals(Class<? extends BedCollectible> collectibleClass) {
        return collectibleClass.isAssignableFrom(getClass());
    }

    public boolean isFree() {
        return ranks.isEmpty() || ranks.stream().allMatch(rank -> rank.equals(GroupType.DEFAULT));
    }

    public boolean hasPermission(Profile profile) {
        if (isFree()) return true;

        if (!ranks.isEmpty() && ranks.stream().anyMatch(rank -> profile.getGroup().getType().ordinal() >= rank.ordinal()))
            return true;

        return profile.hasPermission(getPermission());
    }

    public String getPermission() {
        return "arcade.bedwars.collectible." + type.getName().toLowerCase() + "." + name.toLowerCase();
    }
}
