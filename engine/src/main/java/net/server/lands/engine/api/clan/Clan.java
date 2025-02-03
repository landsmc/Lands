package net.server.lands.engine.api.clan;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.metadata.ClanMetadata;
import net.server.lands.engine.api.clan.metadata.tag.ClanTag;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import lombok.Getter;
import net.server.lands.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import net.server.lands.engine.api.clan.metadata.toggle.ClanToggle;
import net.server.lands.engine.api.clan.metadata.user.ClanUser;
import net.server.lands.engine.api.clan.metadata.user.role.ClanRole;
import net.server.lands.engine.profile.Profile;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class Clan {

    private final UUID id;

    private String name, tag;

    private ClanMetadata metadata;

    public Clan(UUID author, UUID id, String name, String tag) {
        this.id = id;

        this.name = name;
        this.tag = tag;

        this.metadata = new ClanMetadata();

        this.metadata.setAuthor(author);
        this.metadata.getUsers().put(author, new ClanUser(author, ClanRole.ADMIN));

        Engine.getClanData().save(this);
    }

    protected void save(String... fields) {
        for (String field : fields)
            Engine.getClanData().update(this, field);
    }

    public void setName(String name) {
        this.name = name;
        save("name");
    }

    public void setTag(String tag) {
        this.tag = tag;
        save("tag");
    }

    public boolean isAuthor(UUID author) {
        return metadata.getAuthor().equals(author);
    }

    public void disband() {
        for (UUID uuid : getUsers().keySet()) {
            Profile profile = Engine.getProfileData().of(uuid);

            if (profile == null) continue;

            profile.setClan(Constant.CONSOLE_ID);
        }

        getUsers().clear();

        Engine.getClanData().delete(this);
    }

    // Metadata
    public void updateMetadata(ClanMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }

    // Users
    public Map<UUID, ClanUser> getUsers() {
        return metadata.getUsers();
    }

    public Set<ClanUser> getUserList() {
        return new HashSet<>(getUsers().values());
    }

    public boolean isUser(UUID id) {
        return getUsers().containsKey(id);
    }

    public ClanUser getUser(UUID id) {
        return getUsers().get(id);
    }

    public boolean hasRole(UUID id, ClanRole role) {
        ClanUser user = getUser(id);

        return user != null && user.getRole().ordinal() >= role.ordinal();
    }

    public void send(String message) {
        getUserList().forEach(user -> {
            Profile profile = Engine.getProfileController().of(user.getId());

            if (profile != null)
                profile.send(Constant.CLAN_CHAT_PREFIX + message);
        });
    }

    // Clan Tag
    public ClanTag getClanTag() {
        return metadata.getClanTag();
    }

    public void setClanTag(ClanTagBuilder tag) {
        getClanTag().change(tag.id());
        updateMetadata(metadata);
    }

    public ClanTagBuilder getClanTagBuilder() {
        return ClanTagCacheLoader.fromName(getClanTag().getTag());
    }

    public boolean isUsingClanTag(String name) {
        return getClanTagBuilder() != null && getClanTagBuilder().getName().equalsIgnoreCase(name);
    }

    public List<ClanTagBuilder> getClanTags() {
        List<ClanTagBuilder> list = new ArrayList<>();

        for (String clanTag : getClanTag().getClanTags()) {
            ClanTagBuilder builder = ClanTagCacheLoader.fromName(clanTag);

            if (builder != null)
                list.add(builder);
        }

        return list;
    }

    // Toggle
    public ClanToggle getToggle() {
        return metadata.getToggle();
    }

    public void updateToggle(ClanToggle toggle) {
        metadata.setToggle(toggle);
        updateMetadata(metadata);
    }
}
