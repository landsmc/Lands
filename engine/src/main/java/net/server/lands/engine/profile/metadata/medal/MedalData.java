package net.server.lands.engine.profile.metadata.medal;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.api.medal.Medal;

@Getter
@Setter
public class MedalData {

    private String lastId = Medal.none().id(), id = Medal.none().id();

    private long updatedAt = -1L;

    public void change(Medal medal) {
        this.lastId = getId();
        this.id = medal.id();

        this.updatedAt = System.currentTimeMillis();
    }
}
