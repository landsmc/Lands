package net.server.lands.engine.api.party;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.party.objects.reconnect.PartyReconnect;
import net.server.lands.engine.api.party.objects.type.PartyType;
import net.server.lands.engine.api.party.objects.user.PartyUser;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.util.list.StringUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Getter
public class Party {

    private final String id;

    private UUID chief;
    private PartyType type;

    private final List<PartyUser> users;
    private final List<PartyReconnect> reconnects;

    private int slots;

    public Party(Profile chief) {
        this(chief, PartyType.PUBLIC, 12);
    }

    public Party(Profile chief, PartyType type, int slots) {
        this.id = StringUtil.generateExclusiveCode(8);
        this.chief = chief.getId();

        this.type = type;
        this.slots = slots;

        this.users = new ArrayList<>(Collections.singletonList(new PartyUser(chief.getId())));
        this.reconnects = new CopyOnWriteArrayList<>();

        chief.setParty(id);

        send(chief.getColoredName() + "§e entrou.");

        Engine.getPartyData().save(this);
    }

    protected void update() {
        Engine.getPartyData().update(this);
    }

    // Disband
    public void disband() {
        for (PartyUser user : users) {
            Profile profile = user.getProfile();

            if (profile == null) continue;

            profile.removeParty();
        }

        send("§eA party foi desfeita.");

        Engine.getPartyData().remove(id);
    }

    // Chief
    public boolean isChief(UUID chief) {
        return this.chief.equals(chief);
    }

    public void setChief(Profile chief) {
        this.chief = chief.getId();

        send(chief.getColoredName() + "§e virou o líder da party.");
        update();
    }

    // Type
    public void setType(PartyType type) {
        this.type = type;

        send("§eA party se tornou " + type.getName().toLowerCase() + ".");
        update();
    }

    public boolean isType(PartyType type) {
        return this.type.equals(type);
    }

    // Slots
    public void setSlots(int slots) {
        this.slots = slots;
        update();
    }

    public boolean isFull() {
        return users.size() >= slots;
    }

    public List<UUID> getPossibleReserves(Slot slot) {
        List<UUID> reserves = new ArrayList<>();

        int maxPlayers = slot.getMaxPlayers() - 1; // Ex: SOLO (Max Players: 2 - 1 = 1)

        List<PartyUser> users = getUsersExceptChief();

        // Tem usuários na party
        if (!users.isEmpty()) {
            users = users.subList(0, Math.min(users.size(), maxPlayers));

            reserves.addAll(users.stream()
                    .map(PartyUser::getId)
                    .collect(Collectors.toList()));
        }

        return reserves;
    }

    // Message Sender
    public void send(String message) {
        users.forEach(user -> {
            Profile profile = user.getProfile();

            if (profile != null && profile.isOnline())
                profile.send("§d(PARTY) " + message);
        });
    }

    // Reconnect
    public boolean hasReconnect(UUID id) {
        return getReconnect(id) != null;
    }

    public PartyReconnect getReconnect(UUID id) {
        return reconnects.stream().filter(reconnect -> reconnect.getId().equals(id)).findFirst().orElse(null);
    }

    public void reconnect(Profile profile) {
        if (isFull())
            setSlots(slots + 1);

        profile.setParty(this.id);

        send(profile.getColoredName() + "§e reconectou-se.");

        this.users.add(new PartyUser(profile.getId()));
        update();
    }

    public void disconnect(Profile profile) {
        if (!isUser(profile.getId())) return;

        if (getTotalUsers() - 1 <= 1) {
            disband();
            return;
        }

        PartyUser user = getUser(profile.getId());

        profile.removeParty();

        Engine.getPartyData().saveReconnect(profile.getId(), id);

        send(profile.getColoredName() + "§e desconectou e será retirado em 3 minutos.");

        this.users.remove(user);
        update();
    }

    // Users

    public void addUser(UUID id) {
        if (isUser(id)) return;

        PartyUser user = new PartyUser(id);

        Profile profile = user.getProfile();

        if (profile != null) {
            profile.setParty(this.id);

            send(profile.getColoredName() + "§e entrou.");

            this.users.add(user);
            update();
        } else {
            Engine.getLogger().warning("[Party] Erro ao adicionar usuário na party. (Código: " + id + ")");
        }
    }

    public PartyUser getUser(UUID id) {
        return this.users.stream().filter(user -> user.getId() == id).findFirst().orElse(null);
    }

    public void removeUser(UUID id) {
        if (!isUser(id)) return;

        // Se só existir ele e mais outro, acabar a party.
        if (getTotalUsers() - 1 <= 1) {
            disband();
            return;
        }

        PartyUser user = getUser(id);

        if (user != null) {
            Profile profile = user.getProfile();

            if (profile != null) {
                profile.removeParty();

                send(profile.getColoredName() + "§e saiu.");
            }

            this.users.remove(user);
            update();
        }
    }

    public int getTotalUsers() {
        return users.size();
    }

    public List<PartyUser> getUsersExceptChief() {
        if (users.size() <= 1)
            return Collections.emptyList();

        return this.users.stream()
                .filter(user -> !isChief(user.getId()))
                .collect(Collectors.toList());
    }

    public boolean isUser(UUID id) {
        return this.users.stream().anyMatch(user -> user.getId().equals(id));
    }
}
