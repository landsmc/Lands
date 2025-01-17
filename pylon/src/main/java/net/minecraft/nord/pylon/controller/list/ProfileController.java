package net.minecraft.nord.pylon.controller.list;

import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.nord.pylon.controller.Controller;
import net.minecraft.nord.pylon.profile.Profile;

import java.util.UUID;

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
}
