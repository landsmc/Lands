package net.server.lands.engine.backend.database.type.redis.message.list.payment;

import lombok.Getter;
import net.server.lands.engine.api.store.payment.Payment;
import net.server.lands.engine.backend.database.type.redis.message.RedisMessage;
import net.server.lands.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
public class PaymentCancelledMessage extends RedisMessage {

    private final Payment payment;

    public PaymentCancelledMessage(Payment payment) {
        super(RedisChannel.PAYMENT_CANCELLED);

        this.payment = payment;
    }
}
