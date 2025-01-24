package br.minecraft.nord.engine.backend.data.list.profile;

import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.*;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.backend.data.template.EntityTemplate;
import br.minecraft.nord.engine.backend.database.type.mongo.MongoDatabase;
import br.minecraft.nord.engine.backend.database.type.redis.RedisDatabase;
import br.minecraft.nord.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import br.minecraft.nord.engine.controller.list.ProfileController;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.util.list.JsonUtil;
import br.minecraft.nord.engine.util.list.Validator;
import org.bson.Document;

import java.util.*;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class ProfileData implements EntityTemplate<Profile> {

    private final MongoCollection<Document> collection;

    private final RedisDatabase redis;

    private final ProfileController controller;

    private final String PROFILE_REDIS_KEY = "profile:";


    public ProfileData(MongoDatabase mongo, RedisDatabase redis, ProfileController controller) {
        this.collection = mongo.getDatabase().getCollection("profile");

        this.collection.createIndexes(Arrays.asList(
                new IndexModel(Indexes.ascending("id"), new IndexOptions().unique(true)),
                new IndexModel(Indexes.ascending("name")),
                new IndexModel(Indexes.ascending("metadata.address"))
        ));

        this.redis = redis;
        this.controller = controller;
    }

    @Override
    public Profile save(Profile profile) {
        Document element = collection.find(Filters.eq("id", profile.getId().toString())).first();

        if (element == null) {
            collection.insertOne(Document.parse(Engine.getGson().toJson(profile)));

            redis.save(PROFILE_REDIS_KEY + profile.getId(), profile);
            controller.save(profile);
        } else
            profile = Engine.getGson().fromJson(Engine.getGson().toJson(element), Profile.class);

        return profile;
    }

    @Override
    public void delete(Profile profile) {
        Document element = collection.find(Filters.eq("id", profile.getId().toString())).first();

        if (element != null) {
            collection.deleteOne(element);

            redis.delete(PROFILE_REDIS_KEY + profile.getId());
            controller.remove(profile.getId());
        }
    }

    @Override
    public synchronized void update(Profile profile, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(profile);

            Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

            Document element = collection.find(Filters.eq("id", profile.getId().toString())).first();

            if (element != null) {
                collection.updateOne(element, new Document(value != null ? "$set" : "$unset", new Document(field, value)));

                redis.update(PROFILE_REDIS_KEY + profile.getId(), profile);

                // Enviar mensagem para o Redis
                new ProfileUpdateFieldMessage(profile, field, tree.get(field)).submit();
            }
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Não foi possível atualizar o campo \"" + field + "\" na conta de " + profile.getNickname(), e);
        }
    }

    @Override
    public void startExpiration(Profile profile) {
        controller.remove(profile.getId());

        redis.cache(PROFILE_REDIS_KEY + profile.getId(), 80);
    }

    public void removeCache(UUID id) {
        controller.remove(id);

        redis.delete(PROFILE_REDIS_KEY + id);
    }

    @Override
    public void cancelExpiration(Profile profile) {
        redis.persist(PROFILE_REDIS_KEY + profile.getId());
    }

    @Override
    public Profile of(UUID id, boolean save) {
        Profile profile = controller.of(id);

        // Não encontrou no cache, buscar no Redis
        if (profile == null) {
            profile = redis.load(PROFILE_REDIS_KEY + id, Profile.class);

            // Não encontrou no Redis, buscar no Mongo
            if (profile == null) {
                Document element = collection.find(Filters.eq("id", id.toString())).first();

                // Encontrou a conta
                if (element != null) {
                    profile = Engine.getGson().fromJson(Engine.getGson().toJson(element), Profile.class);

                    if (profile != null && save) {
                        controller.save(profile);

                        redis.save(PROFILE_REDIS_KEY + id, profile);
                    }

                }
            }
        }

        return profile;
    }

    @Override
    public Profile of(String name) {
        Profile profile = controller.of(name);

        if (profile == null) {
            Document element = collection.find(Filters.regex("name", Validator.caseInsensitive(name))).first();

            if (element != null)
                profile = Engine.getGson().fromJson(Engine.getGson().toJson(element), Profile.class);
        }

        return profile;
    }

    @Override
    public List<Profile> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Profile.class))
                .collect(Collectors.toList());
    }

    @Override
    public void bulkWrite(List<UpdateManyModel<Document>> modelList) {
        collection.bulkWrite(modelList);
    }

    @Override
    public Collection<Profile> ranking(String field, int limit) {
        return collection.find()
                .sort(Sorts.descending(field))
                .limit(limit * 2)
                .into(new ArrayList<>())
                .stream().map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Profile.class))
                .collect(Collectors.toList());
    }

    public List<Profile> getAlternatives(String address) {
        return collection.find(Filters.eq("metadata.address", address))
                .hint(Document.parse("{'metadata.address': 1}"))
                .into(new ArrayList<>())
                .stream()
                .map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Profile.class))
                .collect(Collectors.toList());
    }

    public boolean isLimitAlternatives(String name, String address) {
        int alternativeSize = getAlternatives(address).size();

        Profile profileWithName = of(name);

        return profileWithName == null && alternativeSize >= Constant.ALT_LIMIT_SIZE;
    }
}
