package br.lands.dev.engine.api.party;

import lombok.Getter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.party.objects.type.PartyType;
import br.lands.dev.engine.api.party.objects.user.PartyUser;
import br.lands.dev.engine.util.list.StringUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
public class Party {

    private final String id;

    private UUID chief;
    private PartyType type;

    private final List<PartyUser> users;

    private int slots;

    public Party(Account chief) {
        this(chief, PartyType.PUBLIC, 12);
    }

    public Party(Account chief, PartyType type, int slots) {
        this.id = StringUtil.generateExclusiveCode(8);
        this.chief = chief.getId();

        this.type = type;
        this.slots = slots;

        this.users = new ArrayList<>(Collections.singletonList(new PartyUser(chief.getId())));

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
            Account account = user.getProfile();

            if (account == null) continue;

            account.removeParty();
        }

        send("§eA party foi desfeita.");

        Engine.getPartyData().remove(id);
    }

    // Chief
    public boolean isChief(UUID chief) {
        return this.chief.equals(chief);
    }

    public void setChief(Account chief) {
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

    public List<UUID> getPossibleReserves(Room arena) {
        List<UUID> reserves = new ArrayList<>();

        int maxPlayers = arena.getMaxPlayers() - 1; // Ex: SOLO (Max Players: 2 - 1 = 1)

        List<PartyUser> users = getUsersExceptChief();

        // Tem usuários na party
        if (!users.isEmpty()) {
            users = users.subList(0, Math.min(users.size(), maxPlayers));

            reserves.addAll(users.stream()
                    .map(PartyUser::getId)
                    .toList());
        }

        return reserves;
    }

    // Message Sender
    public void send(String message) {
        users.forEach(user -> {
            Account account = user.getProfile();

            if (account != null && account.isOnline())
                account.send("§d(PARTY) " + message);
        });
    }

    // Reconnect
    public void reconnect(Account account) {
        if (isUser(account.getId())) return;

        if (isFull())
            setSlots(slots + 1);

        account.setParty(this.id);

        send(account.getColoredName() + "§e reconectou-se.");

        this.users.add(new PartyUser(account.getId()));
        update();
    }

    public void disconnect(Account account) {
        if (!isUser(account.getId())) return;

        if (getTotalUsers() - 1 <= 1) {
            disband();
            return;
        }

        PartyUser user = getUser(account.getId());

        account.removeParty();

        Engine.getPartyData().saveReconnect(account.getId(), id);

        send(account.getColoredName() + "§e desconectou e será retirado em 3 minutos.");

        this.users.remove(user);
        update();
    }

    // Users

    public void addUser(UUID id) {
        if (isUser(id)) return;

        PartyUser user = new PartyUser(id);

        Account account = user.getProfile();

        if (account != null) {
            account.setParty(this.id);

            send(account.getColoredName() + "§e entrou.");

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
        if (!isUser(id)) {
            return;
        }

        // Se só existir ele e mais outro, acabar a party.
        if (getTotalUsers() - 1 <= 1) {
            disband();
            return;
        }

        PartyUser user = getUser(id);

        if (user != null) {
            Account account = user.getProfile();

            if (account != null) {
                account.removeParty();

                send(account.getColoredName() + "§e saiu.");
            } else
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
