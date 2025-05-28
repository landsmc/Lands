package br.lands.dev.engine.backend.database.type.redis.message.list.account.punishment;

import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.backend.database.type.redis.message.RedisMessage;
import br.lands.dev.engine.backend.database.type.redis.message.channel.RedisChannel;
import lombok.Getter;

import java.util.UUID;

@Getter
public class AccountViewPunishmentMessage extends RedisMessage {

    private final UUID requester, target;

    private final PunishmentCategory category;

    public AccountViewPunishmentMessage(UUID requester, UUID target, PunishmentCategory category) {
        super(RedisChannel.ACCOUNT_VIEW_PUNISHMENT);

        this.requester = requester;
        this.target = target;

        this.category = category;
    }
}
