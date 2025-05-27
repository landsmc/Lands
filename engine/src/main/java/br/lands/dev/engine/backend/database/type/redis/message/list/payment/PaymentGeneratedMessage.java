package br.lands.dev.engine.backend.database.type.redis.message.list.payment;

import lombok.Getter;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;

@Getter
public class PaymentGeneratedMessage extends RedisMessage {

    private final String id;

    public PaymentGeneratedMessage(String id) {
        super(RedisChannel.PAYMENT_GENERATED);

        this.id = id;
    }
}
