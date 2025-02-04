package net.server.lands.engine.backend.data.list.api;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.invite.ClanInvite;
import net.server.lands.engine.backend.database.type.mongo.MongoDatabase;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.util.list.JsonUtil;
import net.server.lands.engine.util.list.Validator;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.Indexes;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ClanData {

    private final MongoCollection<Document> collection;
    private final RedisDatabase redis;

    private final String CLAN_REDIS_KEY = "clan:",
            CLAN_INVITE_REDIS_KEY = "clan-invite:";


    public ClanData(MongoDatabase mongo, RedisDatabase redis) {
        this.collection = mongo.getDatabase().getCollection("clans");

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(Indexes.ascending("id")),
                new IndexModel(Indexes.ascending("name")),
                new IndexModel(Indexes.ascending("tag"))
        ));

        this.redis = redis;
    }

    public void save(Clan clan) {
        Document element = collection.find(Filters.eq("id", clan.getId().toString())).first();

        if (element == null) {
            collection.insertOne(Document.parse(Engine.getGson().toJson(clan)));

            redis.save(CLAN_REDIS_KEY + clan.getId(), clan, 60 * 5);
        }
    }

    public Clan fromId(UUID id, boolean cache) {
        Clan clan = redis.load(CLAN_REDIS_KEY + id, Clan.class);

        if (clan == null) {
            Document element = collection.find(Filters.eq("id", id.toString())).first();

            if (element != null) {
                clan = Engine.getGson().fromJson(Engine.getGson().toJson(element), Clan.class);

                if (clan != null && cache)
                    redis.save(CLAN_REDIS_KEY + id, clan, 60 * 5);
            }
        }

        return clan;
    }

    public Clan fromName(String name, boolean cache) {
        Clan clan = null;

        Document element = collection.find(Filters.regex("name", Validator.caseInsensitive(name))).first();

        if (element != null) {
            clan = Engine.getGson().fromJson(Engine.getGson().toJson(element), Clan.class);

            if (clan != null && cache)
                redis.save(CLAN_REDIS_KEY + clan.getId(), clan, 60 * 5);
        }

        return clan;
    }

    public Clan fromTag(String tag, boolean cache) {
        Clan clan = null;

        Document element = collection.find(Filters.regex("tag", Validator.caseInsensitive(tag))).first();

        if (element != null) {
            clan = Engine.getGson().fromJson(Engine.getGson().toJson(element), Clan.class);

            if (clan != null && cache)
                redis.save(CLAN_REDIS_KEY + clan.getId(), clan, 60 * 5);
        }

        return clan;
    }

    public boolean hasWithName(String name) {
        return fromName(name, false) != null;
    }

    public boolean hasWithTag(String tag) {
        return fromTag(tag, false) != null;
    }

    public void delete(Clan clan) {
        Document element = collection.find(Filters.eq("id", clan.getId().toString())).first();

        if (element != null) {
            collection.deleteOne(element);

            redis.delete(CLAN_REDIS_KEY + clan.getId());
        }
    }

    public void update(Clan clan, String field) {
        JsonObject tree = JsonUtil.jsonTree(clan);

        Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

        Document element = collection.find(Filters.eq("id", clan.getId().toString())).first();

        if (element != null) {
            collection.updateOne(element, new Document(value != null ? "$set" : "$unset", new Document(field, value)));

            redis.update(CLAN_REDIS_KEY + clan.getId(), clan);
        }
    }

    public List<Clan> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Clan.class))
                .collect(Collectors.toList());
    }

    /* Clan Invites */
    public List<ClanInvite> inviteList() {
        return redis.loadAll(CLAN_INVITE_REDIS_KEY, ClanInvite.class);
    }

    public ClanInvite getInvite(UUID receiver, String nameOrTag) {
        return inviteList().stream()
                .filter(search -> {
                    Clan clan = search.getClan();

                    return search.getReceiver().equals(receiver) && clan != null
                            && (clan.getName().equalsIgnoreCase(nameOrTag) || clan.getTag().equalsIgnoreCase(nameOrTag));
                })
                .findFirst()
                .orElse(null);
    }

    public ClanInvite getInvite(UUID receiver, UUID sender) {
        return inviteList().stream()
                .filter(search -> {
                    Clan clan = search.getClan();

                    return clan != null && search.getReceiver().equals(receiver) && search.getSender().equals(sender);
                })
                .findFirst()
                .orElse(null);
    }

    public void addInvite(ClanInvite invite) {
        redis.save(CLAN_INVITE_REDIS_KEY + invite.id(), invite, 60);
    }

    public void removeInvite(ClanInvite invite) {
        redis.delete(CLAN_INVITE_REDIS_KEY + invite.id());
    }

    public boolean hasInvite(UUID receiver, String nameOrTag) {
        return getInvite(receiver, nameOrTag) != null;
    }

    public boolean hasInvite(UUID receiver, UUID sender) {
        return getInvite(receiver, sender) != null;
    }
}
