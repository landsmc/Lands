package br.lands.dev.engine.backend.data.list.api;

import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.party.Party;
import br.lands.dev.engine.api.party.objects.reconnect.PartyReconnect;
import br.lands.dev.engine.api.party.objects.user.PartyUser;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class PartyData {

    private static final String PARTY_KEY = "party:",
            PARTY_RECONNECT_KEY = "party-reconnect:";

    private final RedisDatabase redis;

    public void save(Party party) {
        redis.save(PARTY_KEY + party.getId(), party);
    }

    public void remove(String id) {
        redis.delete(PARTY_KEY + id);
    }

    public void update(Party party) {
        redis.update(PARTY_KEY + party.getId(), party);
    }

    public Party of(String id) {
        return redis.load(PARTY_KEY + id, Party.class);
    }

    public Party of(UUID chief) {
        return list().stream()
                .filter(party -> party.isChief(chief))
                .findFirst()
                .orElse(null);
    }

    public void clear() {
        list().forEach(Party::disband);
    }

    public List<Party> list() {
        return redis.loadAll(PARTY_KEY, Party.class);
    }

    // Reconnect
    public void saveReconnect(UUID id, String partyId) {
        redis.save(PARTY_RECONNECT_KEY + id, new PartyReconnect(id, partyId), 60 * 3);
    }

    public PartyReconnect getReconnect(UUID id) {
        return redis.load(PARTY_RECONNECT_KEY + id, PartyReconnect.class);
    }

    public void removeReconnect(UUID id) {
        redis.delete(PARTY_RECONNECT_KEY + id);
    }

    public List<PartyReconnect> getReconnects() {
        return redis.loadAll(PARTY_RECONNECT_KEY, PartyReconnect.class);
    }

    public void checkReconnections() {
        for (PartyReconnect reconnect : getReconnects()) {

            Account account = Engine.getAccountData().of(reconnect.getId());

            // Conta não encontrada
            if (account == null) {
                removeReconnect(reconnect.getId());
                break;
            }

            Party party = reconnect.getParty();

            // Party não encontrada
            if (party == null) {
                removeReconnect(reconnect.getId());
                break;
            }

            // Reconexão expirou
            if (reconnect.hasExpired()) {
                party.send(account.getColoredName() + "§e foi retirado da party.");

                // Se é o líder, procurar por outro
                if (party.isChief(account.getId())) {
                    PartyUser user = party.getUsers().get(Engine.getRandom().nextInt(party.getUsers().size()));

                    if (user == null) {
                        party.send("§eErro ao procurar outro líder.");

                        party.disband();
                        break;
                    }

                    Account chief = user.getProfile();

                    party.setChief(chief);

                    party.send(chief.getColoredName() + "§e é o novo líder da party.");
                }

                removeReconnect(reconnect.getId());
            }
        }
    }
}
