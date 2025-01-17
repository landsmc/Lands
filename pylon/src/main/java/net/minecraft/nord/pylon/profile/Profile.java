package net.minecraft.nord.pylon.profile;

import lombok.Getter;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.api.skin.Skin;
import net.minecraft.nord.pylon.api.skin.enums.SkinCategory;
import net.minecraft.nord.pylon.api.skin.texture.SkinTexture;
import net.minecraft.nord.pylon.profile.metadata.ProfileMetadata;
import net.minecraft.nord.pylon.profile.metadata.fake.Fake;
import net.minecraft.nord.pylon.profile.metadata.group.Group;
import net.minecraft.nord.pylon.profile.metadata.group.data.GroupData;
import net.minecraft.nord.pylon.profile.metadata.group.type.GroupType;
import net.minecraft.nord.pylon.profile.metadata.permission.Permission;
import net.minecraft.nord.pylon.profile.metadata.skin.SkinData;
import net.minecraft.nord.pylon.profile.metadata.toggle.Toggle;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class Profile {

    private final UUID id;
    private String name;

    private ProfileMetadata metadata;

    public Profile(UUID id, String name, boolean original) {
        this.id = id;
        this.name = name;

        // Configurando dados
        ProfileMetadata metadata = new ProfileMetadata();

        metadata.setOriginal(original);

        if (Pylon.isSpecial(id))
            metadata.getGroupData().addGroup(Group.builder().type(GroupType.LEADER).build());

        // Alterar para a skin padrão
        SkinData skinData = metadata.getSkinData();

        if (skinData.getSkin() == null || !skinData.getSkin().isValid()) {
            Skin mainSkin = original ? getMainSkin() : Skin.random();

            if (mainSkin != null)
                skinData.change(mainSkin);
        }

        this.metadata = metadata;
    }

    protected synchronized void save(String... fields) {
        for (String field : fields)
            Pylon.getProfileData().update(this, field);
    }

    public void setName(String name) {
        this.name = name;
        save("name");
    }

    public void check() {
        checkGroupsExpiration();
        checkPermissionsExpiration();
    }

    /* Service Methods */
    public Player player() {
        return Pylon.getService().fetchPlayer(Player.class, id);
    }

    public ProxiedPlayer proxiedPlayer() {
        return Pylon.getService().fetchPlayer(ProxiedPlayer.class, id);
    }

    public void send(String... message) {
        Pylon.getService().send(id, message);
    }

    public void send(BaseComponent... message) {
        Pylon.getService().send(id, message);
    }

    /* Managing metadata */
    public void updateMetadata(ProfileMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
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
        if (getGroups().removeIf(Group::hasExpired))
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

    // Topic: Toggle
    public Toggle getToggle() {
        return metadata.getToggle();
    }

    public void updateToggle(Toggle toggle) {
        metadata.setToggle(toggle);
        updateMetadata(metadata);
    }

    public void resetToggle() {
        updateToggle(new Toggle());
    }

    // Topic: Permissions
    public Set<Permission> getPermissions() {
        return metadata.getPermissions();
    }

    public List<String> getPermissionsKeys() {
        List<String> keys = new ArrayList<>(getGroup().getType().getPermissions());

        keys.addAll(getPermissions().stream().map(Permission::getKey).collect(Collectors.toSet()));

        return keys;
    }

    public void checkPermissionsExpiration() {
        if (getPermissions().removeIf(Permission::hasExpired))
            updateMetadata(metadata);
    }

    public boolean hasPermission(String key) {
        return getPermissionsKeys().stream().anyMatch(key::equalsIgnoreCase);
    }

    public void setPermission(Permission permission) {
        if (hasPermission(permission.getKey())) return;

        getPermissions().add(permission);
        updateMetadata(metadata);
    }

    public void removePermission(String key) {
        if (getPermissions().removeIf(permission -> permission.getKey().equalsIgnoreCase(key)))
            updateMetadata(metadata);
    }

    // Topic: Fake
    public Fake getFake() {
        return metadata.getFake();
    }

    public void setFake(String nickname) {
        getFake().change(nickname);
        updateMetadata(metadata);
    }

    public boolean isUsingFake() {
        return getFake().isValid();
    }

    public String getNickname() {
        return isUsingFake() ? getFake().getNickname() : name;
    }

    // Topic: Cooldown
    public Map<String, Long> getCooldowns() {
        return metadata.getCooldown();
    }

    public long getCooldown(String key) {
        return getCooldowns().get(key.toLowerCase());
    }

    public void setCooldown(String key, long expiresAt) {
        getCooldowns().put(key.toLowerCase(), System.currentTimeMillis() + expiresAt);
        updateMetadata(metadata);
    }

    public void removeCooldown(String key) {
        getCooldowns().remove(key.toLowerCase());
        updateMetadata(metadata);
    }

    public boolean hasCooldown(String key) {
        key = key.toLowerCase();

        if (getCooldowns().containsKey(key)) {
            if (getCooldown(key) > System.currentTimeMillis())
                return true;

            removeCooldown(key);
            return false;
        }

        return true;
    }

    // Topic: Skin
    public SkinData getSkinData() {
        return metadata.getSkinData();
    }

    public Skin getSkin() {
        return getSkinData().getSkin();
    }

    public Skin getLastSkin() {
        return getSkinData().getLast();
    }

    public long getLastUpdateSkin() {
        return getSkinData().getUpdatedAt();
    }

    public void setSkin(Skin skin) {
        getSkinData().change(skin);
        updateMetadata(metadata);
    }

    public Skin getMainSkin() {
        try {
            SkinTexture texture = Pylon.getMojang().getSkinTexture(id);

            if (texture != null) {
                return new Skin(SkinCategory.OWN, id, name, texture);
            }

        } catch (Exception ignored) {
        }

        return null;
    }

    public boolean isUsingSkin(String name) {
        return getSkin().getName().equalsIgnoreCase(name);
    }

    public boolean isUsingSkin(UUID id) {
        return getSkin().getId().equals(id);
    }

    // Topic: Last Join
    public long getLastJoin() {
        return metadata.getLastJoin();
    }

    public void updateLastJoin() {
        metadata.setLastJoin(System.currentTimeMillis());
        updateMetadata(metadata);
    }

    // Topic: Original
    public boolean isOriginal() {
        return metadata.isOriginal();
    }

    public void setOriginal(boolean original) {
        metadata.setOriginal(original);
        updateMetadata(metadata);
    }

    // Topic: Online
    public boolean isOnline() {
        return metadata.isOnline();
    }

    public void setOnline(boolean online) {
        metadata.setOnline(online);
        updateMetadata(metadata);
    }

    // Topic: Address
    public String getAddress() {
        return metadata.getAddress();
    }

    public void setAddress(String address) {
        metadata.setAddress(address);
        updateMetadata(metadata);
    }

    public boolean hasAddress(String address) {
        return getAddress().equalsIgnoreCase(address);
    }
}
