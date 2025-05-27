package br.lands.dev.engine.backend.database.type.redis.message.list.payment;

import lombok.Getter;
import br.lands.dev.engine.api.store.payment.Payment;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
public class PaymentReceivedMessage extends RedisMessage {

    private final Payment payment;

    public PaymentReceivedMessage(Payment payment) {
        super(RedisChannel.PAYMENT_RECEIVED);

        this.payment = payment;
    }
}
