package net.server.lands.engine.backend.data.list.member.list;

import net.server.lands.engine.backend.data.list.member.MemberData;
import net.server.lands.engine.backend.database.type.mongo.MongoDatabase;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;

public class PvPData extends MemberData<PvPMember> {

    public PvPData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "pvp");
    }
}
