package br.lands.dev.engine.backend.database.type.redis.message.list.payment;

import lombok.Getter;
import br.lands.dev.engine.api.store.payment.Payment;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
public class PaymentGenerateMessage extends RedisMessage {

    private final Payment payment;
    private final String product;

    public PaymentGenerateMessage(Payment payment, String product) {
        super(RedisChannel.PAYMENT_GENERATE);

        this.payment = payment;
        this.product = product;
    }
}
