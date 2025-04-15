package net.server.lands.engine.backend.data.list.member.list;

import net.server.lands.engine.backend.data.list.member.MemberData;
import net.server.lands.engine.backend.database.type.mongo.MongoDatabase;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;

public class BedData extends MemberData<BedMember> {

    public BedData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "bedwars");
    }
}
