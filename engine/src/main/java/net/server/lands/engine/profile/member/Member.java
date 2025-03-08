package net.server.lands.engine.profile.member;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.Profile;

import java.util.UUID;

@Getter
public abstract class Member {

    private final UUID id;

    private int coins;

    private final long createdAt;

    public Member(UUID id) {
        this.id = id;

        this.createdAt = System.currentTimeMillis();
    }

    public abstract void save(String... fields);

    public String getName() {
        Profile profile = Engine.getProfileData().of(id, false);

        return profile != null ? profile.getName() : "...";
    }

    public Profile getProfile() {
        return Engine.getProfileData().of(id, false);
    }

    /* Coins */
    public void setCoins(int coins) {
        this.coins = coins;
        save("coins");
    }

    public void addCoins(int coins) {
        if (coins > 0)
            setCoins(getCoins() + coins);
    }

    public void removeCoins(int coins) {
        if (coins > 0 && getCoins() >= coins)
            setCoins(getCoins() - coins);
    }
}
