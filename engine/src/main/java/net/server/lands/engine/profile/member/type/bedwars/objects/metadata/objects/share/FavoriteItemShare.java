package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.share;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.item.BedItem;

import java.util.List;
import java.util.UUID;

@Getter
public class FavoriteItemShare {

    private final static String SHARE_KEY = "bed-share:";

    private final UUID sender, receiver;

    private final List<BedItem> items;

    private final long timestamp = System.currentTimeMillis();

    public FavoriteItemShare(UUID sender, UUID receiver, List<BedItem> items) {
        this.sender = sender;
        this.receiver = receiver;

        this.items = items;

        Engine.getRedis().save(SHARE_KEY + sender + ":" + receiver, this, 60);
    }

    public static List<FavoriteItemShare> list() {
        return Engine.getRedis().loadAll(SHARE_KEY, FavoriteItemShare.class);
    }

    public static FavoriteItemShare of(UUID sender, UUID receiver) {
        return Engine.getRedis().load(SHARE_KEY + sender + ":" + receiver, FavoriteItemShare.class);
    }

    public static void remove(FavoriteItemShare share) {
        Engine.getRedis().delete(SHARE_KEY + share.getSender());
    }

    public String getSenderName() {
        Profile profile = Engine.getProfileData().of(sender);

        return profile != null ? profile.getNickname() : "...";
    }
}
