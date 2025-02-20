package net.server.lands.engine.backend.data.list.member.list;

import net.server.lands.engine.backend.data.list.member.MemberData;
import net.server.lands.engine.backend.database.type.mongo.MongoDatabase;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;
import net.server.lands.engine.profile.member.type.hub.HubMember;

public class HubData extends MemberData<HubMember> {

    public HubData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "hub_member");
    }
}
