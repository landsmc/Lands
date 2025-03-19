package net.server.lands.engine.profile.metadata.friend.info;

import lombok.Getter;
import net.server.lands.engine.profile.metadata.friend.Friend;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class FriendInfo {

    private final Map<UUID, Friend> friends = new ConcurrentHashMap<>();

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
