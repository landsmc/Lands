package net.server.lands.engine.backend.data.list.api;

import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.Indexes;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.pix.objects.order.PixOrder;
import net.server.lands.engine.api.pix.objects.order.product.OrderProduct;
import net.server.lands.engine.backend.database.type.mongo.MongoDatabase;
import net.server.lands.engine.util.list.JsonUtil;
import net.server.lands.engine.util.list.Validator;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class PixData {

    private final MongoCollection<Document> orderCollection, pendingCollection;

    public PixData(MongoDatabase mongo) {
        this.orderCollection = mongo.getDatabase().getCollection("pix_orders");

        this.orderCollection.createIndexes(Arrays.asList(
                new IndexModel(Indexes.ascending("id")),
                new IndexModel(Indexes.ascending("authorId"))
        ));

        this.pendingCollection = mongo.getDatabase().getCollection("pix_pendings");
    }

    public PixOrder createOrder(UUID author, OrderProduct product) {
        PixOrder order = new PixOrder(author, product.getId(), product.getPrice());

        orderCollection.insertOne(Document.parse(Engine.getGson().toJson(order)));

        return order;
    }

    public PixOrder getLastOrder(UUID authorId) {
        List<PixOrder> orders = getAllOrders(authorId);

        return !orders.isEmpty() ? orders.get(orders.size() - 1) : null;
    }

    public PixOrder getOrder(String id) {
        Document document = orderCollection.find(Filters.regex("id", Validator.caseInsensitive(id))).first();

        return document != null ? Engine.getGson().fromJson(document.toJson(), PixOrder.class) : null;
    }

    public void updateOrder(PixOrder order, String field) {
        JsonObject tree = JsonUtil.jsonTree(order);

        Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

        Document document = orderCollection.find(Filters.regex("id", Validator.caseInsensitive(order.getId()))).first();

        if (document != null)
            orderCollection.updateOne(document, new Document(value != null ? "$set" : "$unset", new Document(field, value)));
    }

    public List<PixOrder> getAllOrders(UUID author) {
        return orderCollection.find(Filters.eq("authorId", author))
                .map(doc -> Engine.getGson().fromJson(doc.toJson(), PixOrder.class))
                .into(new ArrayList<>());
    }
}
