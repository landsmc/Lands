package br.minecraft.nord.engine.controller.list;

import net.md_5.bungee.api.chat.BaseComponent;
import br.minecraft.nord.engine.controller.Controller;
import br.minecraft.nord.engine.profile.Profile;

import java.util.UUID;
import java.util.function.Predicate;

public class ProfileController extends Controller<UUID, Profile> {

    @Override
    public void save(Profile profile) {
        getCache().put(profile.getId(), profile);
    }

    public Profile of(String name) {
        return of(profile -> profile.getNickname().equalsIgnoreCase(name));
    }

    public void send(String... message) {
        list().forEach(profile -> profile.send(message));
    }

    public void send(BaseComponent... message) {
        list().forEach(profile -> profile.send(message));
    }

    public void send(Predicate<Profile> filter, String... message) {
        list(filter).forEach(profile -> profile.send(message));
    }

    public void send(Predicate<Profile> filter, BaseComponent... message) {
        list(filter).forEach(profile -> profile.send(message));
    }
}
