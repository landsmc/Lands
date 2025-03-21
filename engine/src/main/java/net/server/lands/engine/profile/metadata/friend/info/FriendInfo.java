package net.server.lands.engine.profile.metadata.friend.info;

import lombok.Getter;
import net.server.lands.engine.profile.metadata.friend.Friend;
import net.server.lands.engine.profile.metadata.friend.info.request.FriendRequest;
import net.server.lands.engine.profile.metadata.friend.info.request.submit.FriendSubmit;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Getter
public class FriendInfo {

    private final Map<UUID, Friend> friends = new ConcurrentHashMap<>();

    private final Set<FriendRequest> requests = new CopyOnWriteArraySet<>();
    private final Set<FriendSubmit> submits = new CopyOnWriteArraySet<>();

    // Requests
    public void addRequest(FriendRequest request) {
        requests.add(request);
    }

    public void removeRequest(UUID author) {
        requests.removeIf(request -> author.equals(request.getAuthor()));
    }

    public void checkRequests() {
        if (requests.isEmpty()) return;

        requests.removeIf(request -> {
            if (request == null) return true;

            return request.hasExpired();
        });
    }

    // Submitted
    public void addSubmit(FriendSubmit submit) {
        submits.add(submit);
    }

    public void removeSubmit(UUID receiver) {
        submits.removeIf(submit -> submit.getReceiver().equals(receiver));
    }

    public void checkSubmits() {
        if (submits.isEmpty()) return;

        submits.removeIf(submit -> {
            if (submit == null) return true;

            return submit.hasExpired();
        });
    }

    // Friend Methods
    public List<Friend> getFriendList() {
        return new ArrayList<>(friends.values());
    }

    public void addFriend(Friend friend) {
        friends.put(friend.getId(), friend);
    }

    public void removeFriend(UUID id) {
        friends.remove(id);
    }
}
