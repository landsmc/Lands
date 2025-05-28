package br.lands.dev.engine.api.rescue.type;

import br.lands.dev.engine.account.metadata.group.type.GroupHierarchy;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.builder.enums.TagCategory;
import br.lands.dev.engine.account.metadata.tag.cache.TagCacheLoader;
import br.lands.dev.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import br.lands.dev.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.api.medal.cache.MedalCacheLoader;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum RescueType {

    RANK("rank", rescue -> {
        GroupType group = GroupType.find(rescue);

        return group != null && (group.isHierarchy(GroupHierarchy.VIP) || group.isHierarchy(GroupHierarchy.EXCLUSIVE));
    }),
    MEDAL("medalha", rescue -> {
        Medal medal = MedalCacheLoader.find(rescue);

        return medal != null;
    }),
    TAG("tag", rescue -> {
        TagBuilder tag = TagCacheLoader.find(rescue);

        return tag != null && tag.isCategory(TagCategory.EXCLUSIVE);
    }),
    CLAN_TAG("clantag", rescue -> {
        ClanTagBuilder clanTag = ClanTagCacheLoader.find(rescue);

        return clanTag != null;
    });

    private final String name;
    private final RescueProvider provider;

    public boolean validate(String rescue) {
        return provider.validate(rescue);
    }

    public static RescueType find(String name) {
        return Stream.of(values())
                .filter(type -> type.name().equalsIgnoreCase(name) || type.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    interface RescueProvider {
        boolean validate(String rescue);
    }
}
