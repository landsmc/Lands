package net.server.lands.arcade.game.arena.context.objects.top.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class TopUser {

    private final UUID id;
    private int value;

    public Profile getAccount() {
        return Engine.getProfileData().of(id);
    }
}
