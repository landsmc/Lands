package br.lands.dev.engine.account.metadata.group;

import lombok.Builder;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.assignment.Assignment;
import br.lands.dev.engine.account.metadata.group.type.GroupType;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class Group {

    private final String id;
    @Builder.Default
    private final Assignment assignment = Assignment.AUTO;

    @Builder.Default
    private final UUID author = Constant.CONSOLE_ID;

    @Builder.Default
    private final long expiresAt = -1L, createdAt = System.currentTimeMillis();

    public GroupType getType() {
        return GroupType.fromName(id);
    }

    public String getName() {
        return getType().getName();
    }

    public String getAuthorName() {
        if (author.equals(Constant.CONSOLE_ID)) return "CONSOLE";

        Account account = Engine.getProfileData().of(author, false);

        return account != null ? account.getName() : "...";
    }

    public ChatColor getColor() {
        return getType().getColor();
    }

    public String getColoredName() {
        return getType().getColoredName();
    }

    public List<String> getPermissions() {
        return getType().getPermissions();
    }

    public boolean isTemporary() {
        return expiresAt > -1L;
    }

    public boolean hasExpired() {
        return isTemporary() && expiresAt <= System.currentTimeMillis();
    }
}
