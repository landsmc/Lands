package br.lands.dev.engine.backend.data.list.api;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.rescue.Rescue;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class RescueData {

    private final MongoCollection<Document> collection;

    public RescueData(MongoDatabase mongo) {
        this.collection = mongo.getDatabase().getCollection("rescue");

        this.collection.createIndex(new Document("id", 1));
    }

    public void save(Rescue rescue) {
        Document document = collection.find(Filters.eq("id", rescue.getId())).first();

        if (document == null)
            collection.insertOne(Document.parse(Engine.getGson().toJson(rescue)));
    }

    public void delete(String id) {
        Document document = collection.find(Filters.eq("id", id)).first();

        if (document != null)
            collection.deleteOne(document);
    }

    public Rescue of(String id) {
        Document document = collection.find(Filters.eq("id", id)).first();

        if (document != null)
            return Engine.getGson().fromJson(document.toJson(), Rescue.class);

        return null;
    }

    public List<Rescue> find() {
        return collection.find()
                .into(new ArrayList<>())
                .stream()
                .map(document -> Engine.getGson().fromJson(document.toJson(), Rescue.class))
                .toList();
    }
}
