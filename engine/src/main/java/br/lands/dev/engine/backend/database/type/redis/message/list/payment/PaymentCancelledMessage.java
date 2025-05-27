package br.lands.dev.engine.backend.database.type.redis.message.list.payment;

import lombok.Getter;
import br.lands.dev.engine.api.store.payment.Payment;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
public class PaymentCancelledMessage extends RedisMessage {

    private final Payment payment;

    public PaymentCancelledMessage(Payment payment) {
        super(RedisChannel.PAYMENT_CANCELLED);

        this.payment = payment;
    }
}
