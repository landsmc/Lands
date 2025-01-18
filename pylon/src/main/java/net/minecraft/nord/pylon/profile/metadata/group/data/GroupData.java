package net.minecraft.nord.pylon.profile.metadata.group.data;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.profile.metadata.group.Group;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

@Getter
@Setter
public class GroupData {

    private Set<Group> groups = new CopyOnWriteArraySet<>(Collections.singletonList(
            Group.builder().id(GroupType.DEFAULT.name()).build()
    )); // Grupo "DEFAULT" adicionado como padrão

    private long updatedAt = System.currentTimeMillis();

    public Group getGroup() {
        return groups.stream()
                .max(Comparator.comparingInt(group -> group.getType().ordinal()))
                .orElse(null);
    }

    public Set<Group> getOrderedGroups() {
        return groups.stream()
                .sorted(Comparator.comparingInt(group -> group.getType().ordinal()))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public boolean hasGroup(GroupType type) {
        return groups.stream().anyMatch(group -> group.getType().ordinal() >= type.ordinal());
    }

    public boolean hasOnlyGroup(GroupType type) {
        return groups.stream().anyMatch(group -> group.getType() == type);
    }

    public void addGroup(Group group) {
        groups.add(group);
    }

    public void removeGroup(String id) {
        groups.removeIf(group -> group.getId() != null && group.getId().equalsIgnoreCase(id));
    }
}
