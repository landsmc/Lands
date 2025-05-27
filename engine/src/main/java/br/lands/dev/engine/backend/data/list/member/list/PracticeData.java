package br.lands.dev.engine.backend.data.list.member.list;

import br.lands.dev.engine.backend.data.list.member.MemberData;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import br.lands.dev.engine.member.type.practice.PracticeMember;

public class PracticeData extends MemberData<PracticeMember> {

    public PracticeData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "practice");
    }
}
