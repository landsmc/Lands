package net.server.lands.engine.backend.data.list.api;

import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReplaceOptions;
import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.http.mercadopago.MercadoPagoCheckout;
import net.server.lands.engine.api.store.payment.Payment;
import net.server.lands.engine.api.store.payment.objects.state.PaymentState;
import net.server.lands.engine.backend.database.type.mongo.MongoDatabase;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.util.list.JsonUtil;
import org.bson.Document;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class PaymentData {

    private final MongoCollection<Document> collection;
    private final RedisDatabase redis;

    private static final String PAYMENT_REDIS_KEY = "payment$";

    @Getter
    private final Map<String, Payment> payments;

    public PaymentData(MongoDatabase mongo, RedisDatabase redis) {
        this.collection = mongo.getDatabase().getCollection("payments");

        this.collection.createIndex(Indexes.ascending("id"));

        this.redis = redis;

        this.payments = new ConcurrentHashMap<>();

        // Adicionar pagamentos do MongoDB para a lista 'payments'
        CompletableFuture.runAsync(() -> {
            try {
                List<Payment> loadedPayments = collection.find()
                        .into(new ArrayList<>())
                        .stream()
                        .map(doc -> Engine.getGson().fromJson(doc.toJson(), Payment.class))
                        .toList();

                loadedPayments.forEach(payment -> this.payments.put(payment.getId(), payment));

                Engine.getLogger().info("[Payments] Lista de pagamentos carregada com sucesso: " + payments.size());
            } catch (Exception e) {
                Engine.getLogger().log(Level.SEVERE, "Erro ao carregar pagamentos!", e);
            }
        });
    }

    public void save(Payment payment) {

        collection.replaceOne(
                Filters.eq("id", payment.getId()),
                Document.parse(Engine.getGson().toJson(payment)),
                new ReplaceOptions().upsert(true)
        );

        redis.save(PAYMENT_REDIS_KEY + payment.getId(), payment, 60 * 5);

        payments.put(payment.getId(), payment);
    }

    public Payment get(String id) {
        Payment payment = redis.load(PAYMENT_REDIS_KEY + id, Payment.class);

        if (payment == null) {
            Document document = collection.find(Filters.eq("id", id)).first();

            if (document != null)
                payment = Engine.getGson().fromJson(document.toJson(), Payment.class);
        }

        if (payment != null)
            payments.put(id, payment);

        return payment;
    }

    public void update(Payment payment, String field) {
        JsonObject tree = JsonUtil.jsonTree(payment);

        Object value = tree.has(field) ? JsonUtil.elementToBson(tree.get(field)) : null;

        collection.updateOne(
                Filters.eq("id", payment.getId()),
                new Document(value != null ? "$set" : "$unset", new Document(field, value))
        );

        redis.update(PAYMENT_REDIS_KEY + payment.getId(), payment, 60 * 5);

        payments.put(payment.getId(), payment);
    }

    public boolean isBoughtProduct(UUID payer, String id) {
        return getPaymentByPayer(payer).stream().anyMatch(payment -> payment.getProductId().equalsIgnoreCase(id) && payment.isState(PaymentState.APPROVED));
    }

    public List<Payment> getPaymentByPayer(UUID payer) {
        return collection.find(Filters.eq("payerId", payer.toString()))
                .into(new ArrayList<>())
                .stream()
                .map(doc -> Engine.getGson().fromJson(doc.toJson(), Payment.class))
                .collect(Collectors.toList());
    }

    public List<Payment> findAll() {
        return new ArrayList<>(payments.values());
    }

    public void checkPayments() {
        List<Payment> paymentList = this.findAll().stream()
                .filter(payment -> payment.isState(PaymentState.PENDING))
                .toList();

        Engine.getLogger().info("[Payments] Verificando " + paymentList.size() + " pagamentos...");

        int verified = 0, paid = 0, cancelled = 0;

        for (Payment payment : paymentList) {
            String id = payment.getId();

            String transactionId = MercadoPagoCheckout.isPaid(id);

            if (transactionId != null) {
                payment.paid(transactionId);
                paid++;
                continue;
            }

            if (payment.hasExpired()) {
                payment.cancel();
                cancelled++;
                continue;
            }

            verified++;
        }

        Engine.getLogger().info("[Payments] " + verified + " pagamentos foram verificados. "
                + paid + " pagos e " + cancelled + " cancelados!");
    }
}
