package net.server.lands.engine.proxy.service.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.proxy.service.event.EventHandler;

import java.lang.reflect.Field;

@Getter
@AllArgsConstructor
public class ProfileUpdateFieldEvent extends EventHandler {

    private final Profile profile;

    private final Field field;
    private final Object old, value;
}
