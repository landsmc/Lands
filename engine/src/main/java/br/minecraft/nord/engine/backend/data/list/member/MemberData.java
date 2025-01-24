package br.minecraft.nord.engine.backend.data.list.member;

import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateManyModel;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.backend.database.type.mongo.MongoDatabase;
import br.minecraft.nord.engine.backend.database.type.redis.RedisDatabase;
import br.minecraft.nord.engine.controller.list.MemberController;
import br.minecraft.nord.engine.profile.member.Member;
import br.minecraft.nord.engine.util.list.JsonUtil;
import org.bson.Document;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

public class MemberData<T extends Member> {

    private final MongoCollection<Document> collection;
    private final RedisDatabase redis;

    private final MemberController controller;

    private final Type type;
    private final Class<T> generic;

    private final String MEMBER_KEY_FORMAT;

    @SuppressWarnings("unchecked")
    public MemberData(MongoDatabase mongo, RedisDatabase redis, String collectionName) {
        this.collection = mongo.getDatabase().getCollection(collectionName);
        this.collection.createIndex(new Document("id", 1));

        this.redis = redis;
        this.controller = Engine.getMemberController();

        this.type = ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
        this.generic = (Class<T>) type;

        MEMBER_KEY_FORMAT = "member:" + collectionName + ":";
    }

    public T save(T member) {
        Document document = collection.find(Filters.eq("id", member.getId().toString())).first();

        if (document == null) {
            collection.insertOne(Document.parse(Engine.getGson().toJson(member)));

            redis.save(MEMBER_KEY_FORMAT + member.getId(), member);

            controller.save(member);
        } else
            member = Engine.getGson().fromJson(Engine.getGson().toJson(document), type);

        return member;
    }

    public T of(UUID id, boolean storeInRedis) {
        Member member = controller.of(id, generic);

        if (member == null) {
            member = redis.load(MEMBER_KEY_FORMAT + id, generic);

            if (member == null) {
                Document document = collection.find(Filters.eq("id", id.toString())).first();

                if (document != null)
                    member = Engine.getGson().fromJson(Engine.getGson().toJson(document), generic);
            }
        }

        if (storeInRedis && member != null)
            redis.save(MEMBER_KEY_FORMAT + member.getId(), member);

        return generic.cast(member);
    }

    public T of(UUID id) {
        return of(id, false);
    }

    public synchronized void update(T member, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(member);

            Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

            Document data = collection.find(Filters.eq("id", member.getId().toString())).first();

            if (data != null) {
                collection.updateOne(data, new Document(value != null ? "$set" : "$unset", new Document(field, value)));

                redis.update(MEMBER_KEY_FORMAT + member.getId().toString(), member);
            }

        } catch (Exception e) {
            e.printStackTrace();

            Engine.getLogger().severe("[Member-Update] Não foi possível atualizar o campo \"" + field + "\" no membro de " + member.getName() + "!");
        }
    }

    public void startExpiration(UUID id) {
        controller.remove(id, generic);

        redis.cache(MEMBER_KEY_FORMAT + id, 300);
    }

    public void cancelExpiration(UUID id) {
        redis.persist(MEMBER_KEY_FORMAT + id);
    }

    public List<T> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(document -> Engine.getGson().fromJson(Engine.getGson().toJson(document), generic))
                .collect(Collectors.toList());
    }

    public void bulkWrite(List<UpdateManyModel<Document>> modelList) {
        collection.bulkWrite(modelList);
    }

    public Collection<T> ranking(String field, int limit) {
        return collection.find()
                .sort(Sorts.descending(field))
                .limit(limit * 2)
                .into(new ArrayList<>())
                .stream()
                .map(document -> Engine.getGson().fromJson(Engine.getGson().toJson(document), generic))
                .collect(Collectors.toList());
    }
}