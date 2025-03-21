package net.server.lands.engine.controller.list;

import net.md_5.bungee.api.chat.BaseComponent;
import net.server.lands.engine.controller.Controller;
import net.server.lands.engine.profile.Profile;

import java.util.List;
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

    public List<Profile> listUnblocked(Profile profile) {
        return list(target -> profile.getToggle().isChatMessagesEnabled() && !profile.hasBlock(target.getId()));
    }

    public void send(String... message) {
        getCache().values().forEach(profile -> profile.send(message));
    }

    public void send(BaseComponent... message) {
        getCache().values().forEach(profile -> profile.send(message));
    }

    public void send(Predicate<Profile> filter, String... message) {
        getCache().values().stream().filter(filter).forEach(profile -> profile.send(message));
    }

    public void send(Predicate<Profile> filter, BaseComponent... message) {
        getCache().values().stream().filter(filter).forEach(profile -> profile.send(message));
    }
}
