package br.lands.dev.engine.backend.data.list.api;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.punishment.Punishment;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.enums.PunishmentReason;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.util.list.JsonUtil;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.Indexes;
import lombok.Getter;
import org.bson.Document;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static br.lands.dev.engine.util.list.Validator.caseInsensitive;

public class PunishmentData {

    private final MongoCollection<Document> collection;

    @Getter
    private final List<Punishment> cache;

    public PunishmentData(MongoDatabase mongo) {
        this.collection = mongo.getDatabase().getCollection("punishments");

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(Indexes.ascending("code")),
                new IndexModel(Indexes.ascending("id"))));

        this.cache = Collections.synchronizedList(new CopyOnWriteArrayList<>());

        cache.addAll(this.list());
    }

    public void save(Punishment punishment) {
        Document element = collection.find(Filters.regex("code", caseInsensitive(punishment.getCode()))).first();

        if (element == null) {
            collection.insertOne(Document.parse(Engine.getGson().toJson(punishment)));

            cache.add(punishment);
        }
    }

    public void update(Punishment punishment, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(punishment);

            Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

            Document element = collection.find(Filters.regex("code", caseInsensitive(punishment.getCode()))).first();

            if (element != null) {
                collection.updateOne(element, new Document(value != null ? "$set" : "$unset", new Document(field, value)));

                int index = cache.indexOf(punishment);

                if (index >= 0)
                    cache.set(index, punishment);
                else
                    cache.add(punishment);
            }
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao atualizar a punição \"" + punishment.getCode() + "\"!", e);
        }
    }

    public Punishment of(String code) {
        Punishment punishment = cache.stream().filter(search -> search.getCode().equalsIgnoreCase(code)).findFirst().orElse(null);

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

    public List<Punishment> of(UUID id) {
        return cache.stream().filter(punishment -> punishment.getId().equals(id)).collect(Collectors.toList());
    }

    public List<Punishment> of(UUID id, PunishmentCategory category) {
        return of(id, punishment -> punishment.getCategory().equals(category));
    }

    public List<Punishment> of(UUID id, Predicate<Punishment> filter) {
        return of(id).stream().filter(filter).collect(Collectors.toList());
    }

    public List<Punishment> list(PunishmentCategory category) {
        return cache.stream().filter(punishment -> punishment.getCategory().equals(category)).collect(Collectors.toList());
    }

    public List<Punishment> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Punishment.class))
                .collect(Collectors.toList());
    }
}
