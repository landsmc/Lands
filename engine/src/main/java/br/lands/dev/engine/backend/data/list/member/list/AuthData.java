package br.lands.dev.engine.backend.data.list.member.list;

import br.lands.dev.engine.backend.data.list.member.MemberData;
import br.lands.dev.engine.backend.database.type.mongo.MongoDatabase;
import br.lands.dev.engine.backend.database.type.redis.RedisDatabase;
import br.lands.dev.engine.member.type.auth.AuthMember;

public class AuthData extends MemberData<AuthMember> {

    public AuthData(MongoDatabase mongo, RedisDatabase redis) {
        super(mongo, redis, "auth");
    }
}
