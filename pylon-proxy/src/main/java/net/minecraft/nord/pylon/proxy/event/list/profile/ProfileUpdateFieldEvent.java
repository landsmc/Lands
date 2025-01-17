package net.minecraft.nord.pylon.proxy.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.proxy.event.EventHandler;

import java.lang.reflect.Field;

@Getter
@AllArgsConstructor
public class ProfileUpdateFieldEvent extends EventHandler {

    private final Profile profile;

    private final Field field;
    private final Object old, value;
}
