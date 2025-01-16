package net.minecraft.nord.pylon.profile;

import lombok.Getter;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.profile.metadata.ProfileMetadata;
import net.minecraft.nord.pylon.profile.metadata.group.Group;
import net.minecraft.nord.pylon.profile.metadata.group.data.GroupData;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

@Getter
public class Profile {

    private final UUID id;
    private String name;

    private ProfileMetadata metadata;

    public Profile(UUID id, String name) {
        this.id = id;
        this.name = name;

        // Configurando dados
        ProfileMetadata metadata = new ProfileMetadata();

        if (Pylon.isSpecial(id))
            metadata.getGroupData().addGroup(Group.builder().type(GroupType.LEADER).build());

        this.metadata = metadata;
    }

    protected void save(String... fields) {
        for (String field : fields) {
        }
    }

    /* Managing cluster */
    public void updateMetadata(ProfileMetadata cluster) {
        this.metadata = cluster;
        save("cluster");
    }

    // Topic: Groups
    public GroupData getGroupData() {
        return metadata.getGroupData();
    }

    public Set<Group> getGroups() {
        return getGroupData().getGroups();
    }

    public Group getGroup() {
        return getGroupData().getGroup();
    }

    public boolean hasGroup(GroupType type) {
        return getGroupData().hasGroup(type);
    }

    public void checkGroupsExpiration() {
        getGroups().removeIf(Group::hasExpired);

        // Se algum grupo foi removido, atualiza o metadata
        if (!getGroups().containsAll(getGroupData().getGroups()))
            updateMetadata(metadata);
    }

    public void setGroup(Group group) {
        if (hasGroup(group.getType())) return;

        GroupData data = getGroupData();

        data.addGroup(group);
        data.setUpdatedAt(System.currentTimeMillis());

        metadata.setGroupData(data);
        updateMetadata(metadata);
    }

    public void removeGroup(GroupType type) {
        if (!hasGroup(type)) return;

        GroupData data = getGroupData();

        data.removeGroup(type);
        data.setUpdatedAt(System.currentTimeMillis());

        metadata.setGroupData(data);
        updateMetadata(metadata);
    }
}
