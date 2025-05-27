package br.lands.dev.engine.backend.data.list.member.list;

import br.lands.dev.engine.backend.data.list.member.MemberData;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import br.lands.dev.engine.member.type.hub.HubMember;

public class HubData extends MemberData<HubMember> {

    public HubData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "hub");
    }
}
