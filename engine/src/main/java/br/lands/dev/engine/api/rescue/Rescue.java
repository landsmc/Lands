package br.lands.dev.engine.api.rescue;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.Group;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.account.metadata.permission.Permission;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.cache.TagCacheLoader;
import br.lands.dev.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import br.lands.dev.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.api.medal.cache.MedalCacheLoader;
import br.lands.dev.engine.api.rescue.type.RescueType;
import br.lands.dev.engine.util.list.StringUtil;
import br.lands.dev.engine.util.list.TimeUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Rescue {

    private final String id = StringUtil.generateExclusiveCode(12);

    private final UUID author;
    private final RescueType type;

    private final String value;

    private final String expiresAt;
    private final long createdAt = System.currentTimeMillis();

    public void validate(Account target) {

        if (value == null || value.isBlank()) return;

        long expiresAt = TimeUtil.getTime(this.expiresAt);

        switch (type) {
            case RANK -> {

                GroupType groupType = GroupType.find(value);

                if (groupType == null) {
                    target.send("§cO rank desta recompensa não foi encontrado.");
                    return;
                }

                Group group = Group.builder()
                        .id(groupType.name())
                        .expiresAt(expiresAt)
                        .build();

                if (target.hasGroup(groupType)) {
                    target.send("§cVocê já possui o rank " + groupType.getColoredName() + "§c!");
                    return;
                }

                target.setGroup(group);
            }

            case TAG -> {

                TagBuilder tag = TagCacheLoader.find(value);

                if (tag == null) {
                    target.send("§cA tag desta recompensa não foi encontrada.");
                    return;
                }

                if (target.hasTag(tag)) {
                    target.send("§cVocê já possui a tag " + tag.getColoredName() + "§c!");
                    return;
                }

                target.setPermission(
                        new Permission(
                                tag.getPermission(),
                                author,
                                expiresAt
                        )
                );
            }

            case MEDAL -> {

                Medal medal = MedalCacheLoader.find(value);

                if (medal == null) {
                    target.send("§cA medalha desta recompensa não foi encontrada.");
                    return;
                }

                if (target.hasMedal(medal)) {
                    target.send("§cVocê já possui a medalha " + medal.getColoredName() + "§c!");
                    return;
                }

                target.setPermission(
                        new Permission(
                                medal.getPermission(),
                                author,
                                expiresAt
                        )
                );
            }

            case CLAN_TAG -> {

                ClanTagBuilder clanTag = ClanTagCacheLoader.find(value);

                if (clanTag == null) {
                    target.send("§cA clan tag desta recompensa não foi encontrada.");
                    return;
                }

                if (target.hasClanTag(clanTag)) {
                    target.send("§cVocê já possui a clan tag " + clanTag.getColoredName() + "§c!");
                    return;
                }

                target.setPermission(
                        new Permission(
                                clanTag.getPermission(),
                                author,
                                expiresAt
                        )
                );
            }
        }

        target.send("§aVocê resgatou a recompensa de %s com sucesso!".formatted(type.getName()));

        Engine.getRescueData().delete(id);
    }

    public String getAuthorName() {
        if (author.equals(Constant.CONSOLE_ID)) return "CONSOLE";

        Account account = Engine.getAccountData().of(this.author, false);

        return account != null ? account.getName() : "CONSOLE";
    }


}
