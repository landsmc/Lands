package br.lands.dev.engine.backend.data.list.profile;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.*;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.backend.data.template.EntityTemplate;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.ProfileUpdateFieldMessage;
import br.lands.dev.engine.controller.list.ProfileController;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.util.list.JsonUtil;
import br.lands.dev.engine.util.list.Validator;
import org.bson.Document;

import java.util.*;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class ProfileData implements EntityTemplate<Account> {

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
    public Account save(Account account) {
        Document element = collection.find(Filters.eq("id", account.getId().toString())).first();

        if (element == null) {
            collection.insertOne(Document.parse(Engine.getGson().toJson(account)));

            redis.save(PROFILE_REDIS_KEY + account.getId(), account, 60 * 5);
            controller.save(account);
        } else
            account = Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class);

        return account;
    }

    @Override
    public void delete(Account account) {
        collection.deleteOne(Filters.eq("id", account.getId().toString()));

        redis.delete(PROFILE_REDIS_KEY + account.getId());
        controller.remove(account.getId());
    }

    @Override
    public void update(Account account, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(account);

            // Salvar no Redis
            redis.update(PROFILE_REDIS_KEY + account.getId(), account, 60 * 5);

            // Armazenar backup para atualizar o MongoDB posteriormente após 1 minuto
            redis.saveDefault(Constant.REDIS_PROFILE_BACKUP_KEY + account.getId(), account.getId(), 60);

            // Enviar mensagem para o Redis
            new ProfileUpdateFieldMessage(account, field, tree.get(field)).submit();
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Não foi possível atualizar o campo \"" + field + "\" na conta de " + account.getNickname(), e);
        }
    }

    public synchronized void refreshData(UUID id) {
        try {
            Account account = redis.load(PROFILE_REDIS_KEY + id, Account.class);

            if (account == null) {
                Document element = collection.find(Filters.eq("id", id.toString())).first();

                if (element != null) {
                    account = Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class);

                    redis.save(PROFILE_REDIS_KEY + id, account, 60 * 5);
                }

                if (account == null) {
                    Engine.getLogger().info("[ProfileData] A conta de " + id + " não foi encontrada.");
                    return;
                }
            }

            JsonObject tree = JsonUtil.jsonTree(account);

            Document update = new Document();

            for (Map.Entry<String, JsonElement> entry : tree.entrySet()) {
                update.append(entry.getKey(), JsonUtil.elementToBson(tree.get(entry.getKey())));
            }

            collection.updateOne(
                    Filters.eq("id", id.toString()),
                    new Document("$set", update)
            );

            if (Engine.getExecutor().isOnlinePlayer(account.getId()))
                controller.save(account);

            redis.delete(Constant.REDIS_PROFILE_BACKUP_KEY + id);
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao tentar atualizar o perfíl '" + id + "' no MongoDB!", e);
        }
    }

    public void refreshAll() {
        listAllOfRedis().forEach(profile -> refreshData(profile.getId()));

        redis.removeAll(Constant.REDIS_PROFILE_BACKUP_KEY);
    }

    public List<Account> listAllOfRedis() {
        return redis.loadAll(PROFILE_REDIS_KEY, Account.class);
    }

    @Override
    public void startExpiration(Account account) {
        controller.remove(account.getId());

        redis.cache(PROFILE_REDIS_KEY + account.getId(), 80);
    }

    public void removeCache(UUID id) {
        controller.remove(id);

        redis.delete(PROFILE_REDIS_KEY + id);
    }

    @Override
    public void cancelExpiration(Account account) {
        redis.persist(PROFILE_REDIS_KEY + account.getId());
    }

    @Override
    public Account of(UUID id, boolean save) {
        Account account = controller.of(id);

        // Não encontrou no cache, buscar no Redis
        if (account == null) {
            account = redis.load(PROFILE_REDIS_KEY + id, Account.class);

            // Não encontrou no Redis, buscar no Mongo
            if (account == null) {
                Document element = collection.find(Filters.eq("id", id.toString())).first();

                // Encontrou a conta
                if (element != null) {
                    account = Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class);

                    if (account != null && save) {
                        controller.save(account);

                        redis.save(PROFILE_REDIS_KEY + id, account, 60 * 5);
                    }

                }
            }
        }

        return account;
    }

    @Override
    public Account of(String name) {
        Account account = controller.of(name);

        if (account == null) {
            Document element = collection.find(Filters.regex("name", Validator.caseInsensitive(name))).first();

            if (element != null)
                account = Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class);
        }

        return account;
    }

    public Account of(String name, boolean cache) {
        Account account = controller.of(name);

        if (account == null) {
            account = listAllOfRedis().stream()
                    .filter(search -> search.getNickname().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null);

            if (account == null) {
                Document element = collection.find(Filters.regex("name", Validator.caseInsensitive(name))).first();

                if (element != null)
                    account = Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class);
            }
        }

        if (account != null && cache)
            redis.save(PROFILE_REDIS_KEY + account.getId(), account, 60 * 5);

        return account;
    }

    @Override
    public List<Account> list() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class))
                .collect(Collectors.toList());
    }

    @Override
    public void bulkWrite(List<UpdateManyModel<Document>> modelList) {
        if (!modelList.isEmpty()) {
            collection.bulkWrite(modelList, new BulkWriteOptions().ordered(false).bypassDocumentValidation(true));
        }
    }

    @Override
    public Collection<Account> ranking(String field, int limit) {
        return collection.find()
                .sort(Sorts.descending(field))
                .limit(limit * 2)
                .into(new ArrayList<>())
                .stream().map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class))
                .collect(Collectors.toList());
    }

    public List<Account> getAlternatives(String address) {
        return collection.find(Filters.eq("metadata.address", address))
                .projection(Projections.include("id", "name")) // Retorna apenas os campos necessários
                .hint(Document.parse("{'metadata.address': 1}"))
                .into(new ArrayList<>())
                .stream()
                .map(element -> Engine.getGson().fromJson(Engine.getGson().toJson(element), Account.class))
                .collect(Collectors.toList());
    }

    public boolean isLimitAlternatives(String name, String address) {
        int alternativeSize = getAlternatives(address).size();

        Account accountWithName = of(name);

        return accountWithName == null && alternativeSize >= Constant.ALT_LIMIT_SIZE;
    }
}
