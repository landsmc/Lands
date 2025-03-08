package net.server.lands.engine.backend.data.list.member.list;

import net.server.lands.engine.backend.data.list.member.MemberData;
import net.server.lands.engine.backend.database.type.mongo.MongoDatabase;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;

public class PracticeData extends MemberData<PracticeMember> {

    public PracticeData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "practice");
    }
}
