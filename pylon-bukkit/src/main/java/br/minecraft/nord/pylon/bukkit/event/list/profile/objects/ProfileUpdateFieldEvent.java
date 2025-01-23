package br.minecraft.nord.pylon.bukkit.event.list.profile.objects;

import lombok.Getter;
import br.minecraft.nord.pylon.bukkit.event.list.profile.ProfileEvent;
import br.minecraft.nord.pylon.profile.Profile;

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
