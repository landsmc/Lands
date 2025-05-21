package net.server.lands.engine.profile;

import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.tag.ClanTag;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import net.server.lands.engine.api.clan.metadata.tag.cache.ClanTagCacheLoader;
import net.server.lands.engine.api.clan.metadata.tag.enums.ClanTagCategory;
import net.server.lands.engine.api.clan.metadata.tag.enums.ClanTagStyle;
import net.server.lands.engine.http.minecraft.MinecraftAccountService;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.api.medal.cache.MedalCacheLoader;
import net.server.lands.engine.api.packet.PacketBuilder;
import net.server.lands.engine.api.packet.cache.PacketCacheLoader;
import net.server.lands.engine.api.party.Party;
import net.server.lands.engine.api.punishment.Punishment;
import net.server.lands.engine.api.punishment.enums.PunishmentCategory;
import lombok.Getter;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.geography.builder.GeographyBuilder;
import net.server.lands.engine.api.punishment.enums.PunishmentReason;
import net.server.lands.engine.api.redirect.Redirect;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.api.skin.enums.SkinCategory;
import net.server.lands.engine.api.skin.texture.SkinTexture;
import net.server.lands.engine.backend.database.type.redis.message.list.arcade.ArcadeRouteSearchMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.clan.ProfileClanModifyMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.group.ProfileGroupChangeMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.message.ProfileSendGlobalMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.route.ProfileRouteSendMessage;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.tag.ProfileTagChangeMessage;
import net.server.lands.engine.profile.metadata.ProfileMetadata;
import net.server.lands.engine.profile.metadata.block.Block;
import net.server.lands.engine.profile.metadata.clan.ClanInfo;
import net.server.lands.engine.profile.metadata.clan.display.ClanDisplay;
import net.server.lands.engine.profile.metadata.fake.Fake;
import net.server.lands.engine.profile.metadata.friend.Friend;
import net.server.lands.engine.profile.metadata.friend.info.FriendInfo;
import net.server.lands.engine.profile.metadata.friend.info.request.FriendRequest;
import net.server.lands.engine.profile.metadata.friend.info.request.submit.FriendSubmit;
import net.server.lands.engine.profile.metadata.group.Group;
import net.server.lands.engine.profile.metadata.group.data.GroupData;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.medal.MedalData;
import net.server.lands.engine.profile.metadata.permission.Permission;
import net.server.lands.engine.profile.metadata.route.Route;
import net.server.lands.engine.profile.metadata.skin.SkinData;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;
import net.server.lands.engine.profile.metadata.tag.cache.TagCacheLoader;
import net.server.lands.engine.profile.metadata.tag.data.TagData;
import net.server.lands.engine.profile.metadata.tag.prefix.TagPrefix;
import net.server.lands.engine.profile.metadata.toggle.Toggle;
import net.server.lands.engine.server.Server;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.TimeUtil;
import net.server.lands.engine.util.list.cooldown.CooldownType;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.github.paperspigot.Title;

import java.util.*;
import java.util.function.Predicate;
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

        if (Engine.isSpecial(id))
            metadata.getGroupData().addGroup(Group.builder().id(GroupType.CEO.name()).build());

        // Alterar para a skin padrão
        SkinData skinData = metadata.getSkinData();

        Skin mainSkin = original ? getMainSkin() : Skin.random();

        if (mainSkin != null)
            skinData.change(mainSkin);

        this.metadata = metadata;
    }

    protected void save(String... fields) {
        for (String field : fields)
            Engine.getProfileData().update(this, field);
    }

    public void setName(String name) {
        this.name = name;
        save("name");
    }

    public void check() {
        checkGroupsExpiration();
        checkPermissionsExpiration();

        checkFriends();
    }

    public boolean isAllowColoredChat() {
        if (isUsingFake()) return false;

        return !getTag().isCategory(TagCategory.NONE);
    }

    @SuppressWarnings("deprecation")
    public void proxyEvaluation(PendingConnection connection) {
        String name = connection.getName();

        String address = connection.getAddress().getAddress().getHostAddress();

        /* Atualizar dados da conta, se necessário */

        // Verificando se é original, e alterar
        if (!isOriginal() && connection.isOnlineMode())
            setOriginal(true);

        // Verificando se o IP é nulo, ou não é similar
        if (getAddress() == null || !hasAddress(address))
            setAddress(address);

        // Verificando se o nome não é similar, e alterando
        if (!this.name.equalsIgnoreCase(name))
            setName(name);

        // Verificando se o grupo é inválido, e removendo o mesmo
        Iterator<Group> iterator = getGroups().iterator();

        while (iterator.hasNext()) {
            Group group = iterator.next();

            if (group.getType() == null) {
                Engine.getLogger().info("Tipo de " + group.getId() + " não encontrado.");

                iterator.remove();
                updateMetadata(metadata);
            }
        }

    }

    /* Service Methods */
    public Player player() {
        return Engine.getExecutor().fetchPlayer(Player.class, id);
    }

    public ProxiedPlayer proxiedPlayer() {
        return Engine.getExecutor().fetchPlayer(ProxiedPlayer.class, id);
    }

    public void send(String... message) {
        Engine.getExecutor().send(id, message);
    }

    public void send(List<String> message) {
        message.forEach(this::send);
    }

    public void send(BaseComponent... message) {
        Engine.getExecutor().send(id, message);
    }

    public void sendGlobal(String message) {
        new ProfileSendGlobalMessage(id, message).submit();
    }

    public void title(String title, String subTitle) {
        player().sendTitle(new Title(Util.color(title), Util.color(subTitle), 0, 20, 60));
    }

    public void title(String title) {
        title(title, "");
    }

    public void sound(Sound sound) {
        player().playSound(sound);
    }

    public void sound(Sound sound, float volume, float pitch) {
        player().playSound(sound, volume, pitch);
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

    public boolean hasOnlyGroup(GroupType type) {
        return getGroupData().hasOnlyGroup(type);
    }

    public boolean isPresentGroup(String id) {
        return getGroups().stream().anyMatch(group -> group.getId().equalsIgnoreCase(id));
    }

    public boolean isVip() {
        return hasGroup(GroupType.PRO);
    }

    public boolean isStaffer() {
        return hasGroup(GroupType.HELPER);
    }

    protected void checkGroupsExpiration() {
        if (getGroups().removeIf(Group::hasExpired))
            updateMetadata(metadata);
    }

    public void setGroup(Group group) {
        if (hasOnlyGroup(group.getType())) return;

        Group mainGroup = getGroup();

        GroupData data = GroupData.copy(getGroupData());

        data.addGroup(group);
        data.setUpdatedAt(System.currentTimeMillis());

        metadata.setGroupData(data);
        updateMetadata(metadata);

        new ProfileGroupChangeMessage(this, ProfileGroupChangeMessage.ChangeType.ASSIGNMENT, mainGroup, group,
                group.getType().ordinal() > mainGroup.getType().ordinal()).submit();
    }

    public void removeGroup(String id) {
        if (!isPresentGroup(id)) return;

        Group mainGroup = getGroup();

        GroupData data = GroupData.copy(getGroupData());

        data.removeGroup(id);
        data.setUpdatedAt(System.currentTimeMillis());

        metadata.setGroupData(data);
        updateMetadata(metadata);

        new ProfileGroupChangeMessage(this, ProfileGroupChangeMessage.ChangeType.REMOVAL, mainGroup, null,
                id.equalsIgnoreCase(mainGroup.getId())).submit();
    }

    // Topic: Packet
    public Set<String> getPackets() {
        return metadata.getPackets();
    }

    public List<PacketBuilder> getPacketsBuilders() {
        return PacketCacheLoader.getPacketList()
                .stream()
                .filter(packet -> metadata.getPackets().stream().anyMatch(name -> packet.id().equalsIgnoreCase(name)))
                .collect(Collectors.toList());
    }

    public boolean hasPacket(PacketBuilder packet) {
        return getPackets().stream().anyMatch(id -> id.equalsIgnoreCase(packet.id()));
    }

    public void setPacket(PacketBuilder packet) {
        getPackets().add(packet.id());
        updateMetadata(metadata);
    }

    public void removePacket(PacketBuilder packet) {
        getPackets().remove(packet.id());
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

    public TagPrefix getTagPrefix() {
        return getToggle().getTagPrefix();
    }

    public void setTagPrefix(TagPrefix prefix) {
        getToggle().setTagPrefix(prefix);
        updateToggle(getToggle());
    }

    public boolean isUsingTagPrefix(TagPrefix prefix) {
        return getTagPrefix().equals(prefix);
    }

    // Topic: Permissions
    public Set<Permission> getPermissions() {
        return metadata.getPermissions();
    }

    public List<String> getPermissionsKeys() {
        List<String> keys = new ArrayList<>();

        getGroups().forEach(group -> keys.addAll(group.getPermissions()));

        keys.addAll(getPermissions().stream().map(Permission::getKey).collect(Collectors.toSet()));

        return keys;
    }

    protected void checkPermissionsExpiration() {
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

    // Topic: Punishments
    public List<Punishment> getPunishments() {
        return Engine.getPunishmentData().of(id);
    }

    public List<Punishment> getPunishments(Predicate<Punishment> filter) {
        return Engine.getPunishmentData().of(id, filter);
    }

    public List<Punishment> getPunishments(PunishmentCategory category) {
        return Engine.getPunishmentData().of(id, category);
    }

    public Punishment getPunishment(PunishmentCategory category) {
        return getPunishments(category).stream()
                .filter(Punishment::isValid)
                .findFirst()
                .orElse(null);
    }

    public boolean hasPunishment(PunishmentCategory category) {
        return getPunishment(category) != null;
    }

    public boolean hasPunishment(PunishmentCategory category, PunishmentReason reason) {
        Punishment punishment = getPunishment(category);

        return punishment != null && punishment.isReason(reason);
    }

    // Topic: Tag
    public TagData getTagData() {
        return metadata.getTagData();
    }

    public TagBuilder getOldTag() {
        return TagCacheLoader.from(getTagData().getLastId());
    }

    public TagBuilder getTag() {
        return TagCacheLoader.from(getTagData().getId());
    }

    public TagBuilder getMainTag() {
        TagBuilder tag = TagCacheLoader.from(builder -> builder.getGroup().equals(getGroup().getType()));

        if (tag == null)
            tag = Tag.DEFAULT.getBuilder();

        return tag;
    }


    public String getColoredName() {
        return getTag().getColor() + (getTag().isCategory(TagCategory.STAFF) ? "§o" : "") + getNickname();
    }

    public boolean hasTag(TagBuilder builder) {
        return builder.has(this);
    }

    public boolean isUsingTag(TagBuilder builder) {
        return getTag().getId().equalsIgnoreCase(builder.getId());
    }

    public void setTag(TagBuilder tag) {
        TagData data = new TagData();

        TagBuilder old = getTag();

        data.setLastId(old != null ? old.getId() : "");
        data.setId(tag.getId());

        data.setChangedAt(System.currentTimeMillis());

        metadata.setTagData(data);
        updateMetadata(metadata);

        // Enviando atualização de tag
        new ProfileTagChangeMessage(id, old, tag).submit();
    }

    // Topic: Medal
    public MedalData getMedalData() {
        return metadata.getMedalData();
    }

    public Medal getMedal() {
        Medal medal =  MedalCacheLoader.fromName(getMedalData().getId());

        // Não tem mais acesso à medalha que está usando
        if (!medal.has(this)) {
            medal = Medal.none();

            setMedal(medal);
        }

        return medal;
    }

    public Medal getLastMedal() {
        return MedalCacheLoader.fromName(getMedalData().getLastId());
    }

    public Set<Medal> getMedals() {
        return MedalCacheLoader.getMedalList()
                .stream()
                .filter(medal -> medal.has(this))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public boolean isUsingMedal(Medal medal) {
        return getMedal().getName().equalsIgnoreCase(medal.getName());
    }

    public boolean hasMedal(Medal medal) {
        return medal.has(this);
    }

    public void setMedal(Medal medal) {
        getMedalData().change(medal);
        updateMetadata(metadata);
    }

    // Topic: Route
    public Route getRoute() {
        return metadata.getRoute();
    }

    public void setRoute(Route route) {
        metadata.setRoute(route);
        updateMetadata(metadata);
    }

    public void setRoute(Server server) {
        setRoute(Route.builder()
                .serverType(server.getType())
                .serverPort(server.getPort())
                .build());
    }

    public ArcadeRoute getArcadeRoute() {
        return getRoute().getArcade();
    }

    public boolean inMatch() {
        ArcadeRoute route = getArcadeRoute();

        return route.isValid() && !route.getArenaId().isEmpty() && route.hasMap();
    }

    public void setArcadeRoute(Room arena, PlayerState state) {
        Server local = Engine.getLocalServer();

        setRoute(Route.builder()
                .serverType(local.getType())
                .serverPort(local.getPort())
                .arcade(getArcadeRouteFromArena(arena, state))
                .updatedAt(System.currentTimeMillis())
                .build());
    }

    public void setArcadeRoute(Room arena, String teamId, PlayerState state) {
        Server server = Engine.getLocalServer();

        setRoute(Route.builder()
                .serverType(server.getType())
                .serverPort(server.getPort())
                .arcade(ArcadeRoute.builder()
                        .arcade(arena.getArcade().getType())
                        .arenaId(arena.id())
                        .mapId(arena.getMap().getId())
                        .type(arena.getType())
                        .slot(arena.getSlot())
                        .serverId(server.getId())
                        .teamId(teamId)
                        .state(state)
                        .build())
                .updatedAt(System.currentTimeMillis())
                .build());
    }

    protected ArcadeRoute getArcadeRouteFromArena(Room arena, PlayerState state) {
        ArcadeType arcade = arena.getArcade().getType();

        // Lista de companheiros
        List<UUID> companions = new ArrayList<>();

        if (hasParty()) {
            Party party = getParty();

            // É o líder da party
            if (party.isChief(id))
                companions.addAll(party.getPossibleReserves(arena));
        }

        return ArcadeRoute.builder()
                .arcade(arcade)
                .slot(arcade.getSlot())
                .state(state)
                .companions(companions)
                .mapId(arena.getMap().getId())
                .maxPlayers(arena.getMaxPlayers())
                .arenaId(arena.id())
                .build();
    }

    public Server getServer() {
        return Engine.getServerData().of(getRoute().getServerPort());
    }

    public ServerType getServerType() {
        return getServer().getType();
    }

    public ServerType getServerLobby() {
        return getServerType().getServerLobby() == null ? ServerType.HUB : getServerType().getServerLobby();
    }

    public boolean inServer(ServerType server) {
        return getServer() != null && getServer().getType().equals(server);
    }

    public boolean inArcade(ArcadeType arcade) {
        return getRoute().hasArcade() && getRoute().getArcade().getArcade().equals(arcade);
    }

    public boolean inArcade(ArcadeRoute route) {
        return getArcadeRoute().equals(route);
    }

    public void buildRedirect(UUID receiver) {
        Engine.getRedirectData().save(new Redirect(id, receiver));
    }

    public void redirectTo(Route route) {
        if (inServer(route.getServerType())) {
            send("§cVocê já está neste servidor!");
            return;
        }

        Engine.getRouteData().save(id, route);

        new ProfileRouteSendMessage(this, route).submit();
    }

    public void redirectTo(ServerType server) {
        redirectTo(Route.builder()
                .serverType(server)
                .build());
    }

    public void redirectTo(ArcadeRoute arcade) {
        redirectTo(Route.builder()
                .serverType(arcade.getArcade().getServer())
                .arcade(arcade)
                .build());
    }

    public void redirectTo(Room arena, PlayerState state) {
        redirectTo(getArcadeRouteFromArena(arena, state));
    }

    public void redirectTo(ArcadeType arcade) {
        redirectTo(arcade, RoomType.CASUAL);
    }

    public void redirectTo(ArcadeType arcade, RoomType type) {
        // Se o jogo puxar jogadores de party, e ele tiver party e não for o líder, não liberar
        if (!arcade.hasFlag(ArcadeFlag.NOT_PULL_PARTY) && hasParty() && !getParty().isChief(id)) {
            send("§cApenas o líder da party pode procurar partidas.");
            return;
        }

        new ArcadeRouteSearchMessage(id, ArcadeRoute.builder()
                .arcade(arcade)
                .slot(arcade.getSlot())
                .type(type)
                .build()).submit();
    }

    public void redirectTo(ArcadeType arcade, net.server.lands.engine.api.arcade.objects.room.map.Map map) {
        redirectTo(arcade, RoomType.CASUAL, map);
    }

    public void redirectTo(ArcadeType arcade, RoomType type, net.server.lands.engine.api.arcade.objects.room.map.Map map) {
        // Se o jogo puxar jogadores de party, e ele tiver party e não for o líder, não liberar
        if (!arcade.hasFlag(ArcadeFlag.NOT_PULL_PARTY) && hasParty() && !getParty().isChief(id)) {
            send("§cApenas o líder da party pode procurar partidas.");
            return;
        }

        new ArcadeRouteSearchMessage(id, ArcadeRoute.builder()
                .arcade(arcade)
                .slot(arcade.getSlot())
                .type(type)
                .mapId(map.getId())
                .build()).submit();
    }

    public void redirectToLobby() {
        redirectTo(getServerType().getServerLobby());
    }

    // Topic: Fake
    public Fake getFake() {
        return metadata.getFake();
    }

    public void setFake(String nickname) {
        Fake fake = new Fake();

        fake.setLastNickname(isUsingFake() ? getFake().getNickname() : "");
        fake.setNickname(nickname);

        fake.setUpdatedAt(System.currentTimeMillis());

        metadata.setFake(fake);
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

    public String getCooldownTime(String key) {
        return TimeUtil.formatCooldown(getCooldown(key));
    }

    public String getCooldownTime(CooldownType type) {
        return getCooldownTime(type.getId());
    }

    public void setCooldown(String key, long expiresAt) {
        getCooldowns().put(key.toLowerCase(), System.currentTimeMillis() + expiresAt);
        updateMetadata(metadata);
    }

    public void setCooldown(CooldownType type, long expiresAt) {
        setCooldown(type.getId(), expiresAt);
    }

    public void removeCooldown(String key) {
        getCooldowns().remove(key.toLowerCase());
        updateMetadata(metadata);
    }

    public boolean hasCooldown(CooldownType type) {
        return hasCooldown(type.getId());
    }

    public boolean hasCooldown(String key) {
        key = key.toLowerCase();

        if (getCooldowns().containsKey(key)) {
            if (getCooldown(key) > System.currentTimeMillis())
                return true;

            removeCooldown(key);
            return false;
        }

        return false;
    }

    // Topic: Blocks
    public Set<Block> getBlocks() {
        return metadata.getBlocks();
    }

    public Block getBlock(UUID id) {
        return getBlocks().stream().filter(block -> block.getId() == id).findFirst().orElse(null);
    }

    public void addBlock(UUID id) {
        getBlocks().add(new Block(id));
        updateMetadata(metadata);
    }

    public void removeBlock(UUID id) {
        getBlocks().removeIf(block -> block.getId() == id);
        updateMetadata(metadata);
    }

    public boolean hasBlock(UUID id) {
        return getBlocks().stream().anyMatch(block -> block.getId() == id);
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
        SkinTexture texture = MinecraftAccountService.getSkinTexture(id);

        if (texture != null)
            return new Skin(SkinCategory.OWN, id, name, texture);

        return null;
    }

    public boolean hasSkin() {
        return getSkin() != null && getSkin().isValid();
    }

    public boolean isUsingOwnSkin() {
        return isUsingSkin(getId());
    }

    public boolean isUsingSkin(String name) {
        return getSkin().getName().equalsIgnoreCase(name);
    }

    public boolean isUsingSkin(UUID id) {
        return getSkin().getId().equals(id);
    }

    public boolean isUsingSkin(SkinTexture texture) {
        return getSkin().getTexture().equals(texture);
    }

    // Topic: Last Join
    public long getCreatedAt() {
        return metadata.getCreatedAt();
    }

    public long getLastJoin() {
        return metadata.getLastJoin();
    }

    public void updateLastJoin() {
        metadata.setLastJoin(System.currentTimeMillis());
        updateMetadata(metadata);
    }

    // Topic: Party
    public Party getParty() {
        if (getPartyId().isEmpty()) return null;

        return Engine.getPartyData().of(getPartyId());
    }

    public String getPartyId() {
        return metadata.getPartyId();
    }

    public boolean hasParty() {
        return getParty() != null;
    }

    public void setParty(String partyId) {
        metadata.setPartyId(partyId);
        updateMetadata(metadata);
    }

    public void removeParty() {
        setParty("");
    }

    // Topic: Friend
    public FriendInfo getFriendInfo() {
        return metadata.getFriendInfo();
    }

    public Set<FriendRequest> getFriendRequests() {
        return getFriendInfo().getRequests();
    }

    public void addFriendRequest(UUID author) {
        getFriendInfo().addRequest(new FriendRequest(author));
        updateMetadata(metadata);
    }

    public void removeFriendRequest(UUID author) {
        getFriendInfo().removeRequest(author);
        updateMetadata(metadata);
    }

    public boolean hasFriendRequest(UUID author) {
        return getFriendRequests().stream().anyMatch(request -> !request.hasExpired() && request.getAuthor().equals(author));
    }

    public Set<FriendSubmit> getFriendSubmits() {
        return getFriendInfo().getSubmits();
    }

    public void addFriendSubmit(UUID receiver) {
        getFriendInfo().addSubmit(new FriendSubmit(receiver));
        updateMetadata(metadata);
    }

    public void removeFriendSubmit(UUID receiver) {
        getFriendInfo().removeSubmit(receiver);
        updateMetadata(metadata);
    }

    public boolean hasFriendSubmit(UUID receiver) {
        return getFriendSubmits().stream().anyMatch(submit -> submit.getReceiver().equals(receiver));
    }

    public void checkFriends() {
        getFriendRequests().forEach(request -> {
            if (request.hasExpired())
                removeFriendRequest(request.getAuthor());
        });

        getFriendSubmits().forEach(submit -> {
            if (submit.hasExpired())
                removeFriendSubmit(submit.getReceiver());
        });
    }

    public List<Friend> getFriends() {
        return getFriendInfo().getFriendList();
    }

    public void addFriend(UUID id) {
        getFriendInfo().addFriend(new Friend(id));
        updateMetadata(metadata);
    }

    public void removeFriend(UUID id) {
        getFriendInfo().removeFriend(id);
        updateMetadata(metadata);
    }

    public boolean isFriend(UUID id) {
        return getFriendInfo().getFriends().containsKey(id);
    }

    public List<Friend> getOnlineFriends() {
        return getFriends().stream()
                .filter(friend -> {
                    Profile profile = Engine.getProfileData().of(friend.getId());

                    return profile != null && profile.isOnline();
                })
                .collect(Collectors.toList());
    }

    public void sendFriendsOnline() {
        List<Friend> onlines = getOnlineFriends();

        if (onlines.size() > 5)
            onlines = onlines.subList(0, 5);

        for (Friend online : onlines) {
            Profile profile = Engine.getProfileData().of(online.getId());

            sendGlobal("§6(AMIGOS) " + profile.getColoredName() + "§e está online.");
        }

        sendFriendJoinMessage();
    }

    protected void sendFriendJoinMessage() {
        for (Friend friend : getFriends()) {
            Profile profile = Engine.getProfileData().of(friend.getId());

            if (profile == null || !profile.isOnline()) continue;

            profile.sendGlobal("§6(AMIGOS) " + getColoredName() + "§e entrou.");
        }
    }

    public void sendFriendQuitMessage() {
        for (Friend friend : getFriends()) {
            Profile profile = Engine.getProfileData().of(friend.getId());

            if (profile == null || !profile.isOnline()) continue;

            profile.sendGlobal("§6(AMIGOS) " + getColoredName() + "§e saiu.");
        }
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

    // Clan Tag
    public ClanInfo getClanInfo() {
        return metadata.getClanInfo();
    }

    public void setClan(UUID clanId) {
        getClanInfo().setClanId(clanId);
        updateMetadata(metadata);

        new ProfileClanModifyMessage(this, clanId).submit();
    }

    public String getClanTagDisplay() {
        Clan clan = getClan();

        return clan.getToggle().getStyle().equals(ClanTagStyle.FIXED)
                ? clan.getTagDisplay()
                : getClanTagBuilder().getColor() + "[" + clan.getTag() + "]";
    }

    public ClanDisplay getClanDisplay() {
        return getClanInfo().getDisplay();
    }

    public void setClanDisplay(ClanDisplay display) {
        getClanInfo().setDisplay(display);
        updateMetadata(metadata);
    }

    public boolean isUsingDisplay(ClanDisplay display) {
        return getClanDisplay().equals(display);
    }

    public Clan getClan() {
        return Engine.getClanData().fromId(getClanInfo().getClanId(), false);
    }

    public boolean hasClan() {
        return getClan() != null;
    }

    public ClanTag getClanTag() {
        return metadata.getClanInfo().getClanTag();
    }

    public void setClanTag(ClanTagBuilder tag) {
        getClanTag().change(tag.id());
        updateMetadata(metadata);
    }

    public boolean hasClanTag(ClanTagBuilder tag) {
        return tag.has(this);
    }

    public ClanTagBuilder getClanTagBuilder() {
        return ClanTagCacheLoader.fromName(getClanTag().getTag());
    }

    public boolean isUsingClanTag(String name) {
        return getClanTagBuilder() != null && getClanTagBuilder().getName().equalsIgnoreCase(name);
    }

    public List<ClanTagBuilder> getClanTags() {
        return ClanTagCacheLoader.list(tag -> tag.isCategory(ClanTagCategory.PLAYER) && tag.has(this));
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

    public GeographyBuilder getGeography() {
        return Engine.getGeography().getGeography(getAddress()).join();
    }

    // Topic: Last Message
    public Profile getLastMessage() {
        return Engine.getProfileController().of(metadata.getLastMessage());
    }

    public boolean hasLastMessage() {
        return getLastMessage() != null;
    }

    public void setLastMessage(UUID lastMessage) {
        metadata.setLastMessage(lastMessage);
        updateMetadata(metadata);
    }

}
