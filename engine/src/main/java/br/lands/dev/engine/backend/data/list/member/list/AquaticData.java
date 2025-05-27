package br.lands.dev.engine.backend.data.list.member.list;

import br.lands.dev.engine.backend.data.list.member.MemberData;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import br.lands.dev.engine.member.type.aquatic.AquaticMember;

public class AquaticData extends MemberData<AquaticMember> {

    public AquaticData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "aquatic");
    }
}
