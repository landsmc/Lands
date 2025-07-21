package br.lands.dev.engine.account.metadata.discord;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.group.Group;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import java.util.List;

@Getter
@Setter
@Builder
public class Discord {
    private String id;
    private long linkedIn;

    public void addRoles(Account account, JDA jda) {
        Guild guild = jda.getGuildById("1068075327533887518");
        if (guild == null) return;

        Member member = guild.getMemberById(getId());
        if (member == null) return;

        List<Role> roles = member.getRoles();
        for (Group group : account.getGroups()) {
            GroupType type = group.getType();
            if (type.getDiscordId() != null && !type.getDiscordId().isEmpty() && roles.stream().noneMatch(g -> g.getId().equals(type.getDiscordId()))) {
                Role role = guild.getRoleById(type.getDiscordId());
                if (role == null) continue;

                guild.addRoleToMember(member, role).queue();
            }
        }
    }

    public void removeRoles(Account account, JDA jda) {
        Guild guild = jda.getGuildById("1068075327533887518");
        if (guild == null) return;

        Member member = guild.getMemberById(getId());
        if (member == null) return;

        List<Role> roles = member.getRoles();
        for (GroupType type : GroupType.values()) {
            if (type.getDiscordId() != null && !type.getDiscordId().isEmpty() && !account.hasGroup(type) && roles.stream().anyMatch(g -> g.getId().equals(type.getDiscordId()))) {
                Role role = guild.getRoleById(type.getDiscordId());
                if (role == null) continue;

                guild.removeRoleFromMember(member, role).queue();
            }
        }
    }
}
