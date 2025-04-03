package net.server.lands.engine.bukkit.service.event.list.profile.objects;

import lombok.Getter;
import net.server.lands.engine.bukkit.service.event.list.profile.ProfileEvent;
import net.server.lands.engine.profile.Profile;

import java.lang.reflect.Field;

@Getter
public class ProfileUpdateFieldEvent extends ProfileEvent {

    private final Field field;
    private final Object old, value;

    public ProfileUpdateFieldEvent(Profile profile, Field field, Object old, Object value) {
        super(profile);

        this.field = field;

        this.old = old;
        this.value = value;
    }
}
