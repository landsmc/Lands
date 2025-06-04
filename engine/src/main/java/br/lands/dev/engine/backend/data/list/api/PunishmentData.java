package br.lands.dev.engine.backend.data.list.api;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.punishment.Punishment;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.enums.PunishmentReason;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import br.lands.dev.engine.util.list.JsonUtil;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.Indexes;
import lombok.Getter;
import org.bson.Document;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static br.lands.dev.engine.util.list.Validator.caseInsensitive;

public class PunishmentData {

    private static final String PUNISHMENT_REDIS_KEY = "punishment@";

    private final MongoCollection<Document> collection;
    private final RedisDatabase redis;

    public PunishmentData(MongoDatabase mongo, RedisDatabase redis) {
        this.collection = mongo.getDatabase().getCollection("punishments");

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(Indexes.ascending("code")),
                new IndexModel(Indexes.ascending("id"))));

        this.redis = redis;

        list().forEach(this::saveInRedis);
    }

    protected void saveInRedis(Punishment punishment) {
        redis.save(PUNISHMENT_REDIS_KEY + punishment.getCode(), punishment);
    }

    public void clear() {
        redis.removeAll(PUNISHMENT_REDIS_KEY);
    }

    public void save(Punishment punishment) {
        Document element = collection.find(Filters.regex("code", caseInsensitive(punishment.getCode()))).first();

        if (element == null) {
            collection.insertOne(Document.parse(Engine.getGson().toJson(punishment)));

            saveInRedis(punishment);
        }
    }

    public void update(Punishment punishment, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(punishment);

            Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

            Document element = collection.find(Filters.regex("code", caseInsensitive(punishment.getCode()))).first();

            if (element != null) {
                collection.updateOne(element, new Document(value != null ? "$set" : "$unset", new Document(field, value)));

                redis.update(PUNISHMENT_REDIS_KEY + punishment.getCode(), punishment);
            }
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao atualizar a punição \"" + punishment.getCode() + "\"!", e);
        }
    }

    public Punishment of(String code) {
        Punishment punishment = redis.load(PUNISHMENT_REDIS_KEY + code, Punishment.class);

        if (punishment == null) {
            Document element = collection.find(Filters.regex("code", caseInsensitive(code))).first();

            if (element != null)
                punishment = Engine.getGson().fromJson(Engine.getGson().toJson(element), Punishment.class);
        }

        return punishment;
    }

    public Punishment get(UUID id, PunishmentCategory category) {
        return of(id, category).stream().filter(Punishment::isValid).findFirst().orElse(null);
    }

    public Punishment get(String address, PunishmentCategory category) {
        return list(category)
                .stream()
                .filter(punishment -> punishment.isValid()
                                      && punishment.getReason().equals(PunishmentReason.BLACKLIST)
                                      && punishment.getAddress().equalsIgnoreCase(address))
                .findFirst()
                .orElse(null);
    }

    public List<Punishment> listOfRedis() {
        return redis.loadAll(PUNISHMENT_REDIS_KEY, Punishment.class);
    }

    public List<Punishment> of(UUID id) {
        return listOfRedis().stream().filter(punishment -> punishment.getId().equals(id)).collect(Collectors.toList());
    }

    public List<Punishment> of(UUID id, PunishmentCategory category) {
        return of(id, punishment -> punishment.getCategory().equals(category));
    }

    public List<Punishment> of(UUID id, Predicate<Punishment> filter) {
        return of(id).stream().filter(filter).collect(Collectors.toList());
    }

    public List<Punishment> list(PunishmentCategory category) {
        return listOfRedis().stream().filter(punishment -> punishment.getCategory().equals(category)).collect(Collectors.toList());
    }

    public List<Punishment> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Punishment.class))
                .collect(Collectors.toList());
    }
}
