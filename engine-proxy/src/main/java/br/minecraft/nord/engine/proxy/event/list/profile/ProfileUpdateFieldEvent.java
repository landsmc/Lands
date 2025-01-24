package br.minecraft.nord.engine.proxy.event.list.profile;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.proxy.event.EventHandler;

import java.lang.reflect.Field;

@Getter
@AllArgsConstructor
public class ProfileUpdateFieldEvent extends EventHandler {

    private final Profile profile;

    private final Field field;
    private final Object old, value;
}
