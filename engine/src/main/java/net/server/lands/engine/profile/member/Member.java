package net.server.lands.engine.profile.member;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.MemberInfo;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;

import java.util.Map;
import java.util.UUID;

@Getter
public abstract class Member {

    private final UUID id;

    private MemberInfo info;

    public Member(UUID id) {
        this.id = id;

        this.info = new MemberInfo();
    }

    public abstract void save(String... fields);

    public String getName() {
        Profile profile = Engine.getProfileData().of(id, false);

        return profile != null ? profile.getName() : "...";
    }

    public Profile getProfile() {
        return Engine.getProfileData().of(id, false);
    }

    /* Member Info */
    public void updateInfo(MemberInfo info) {
        this.info = info;
        save("info");
    }

    // Arcade Menu
    public Map<String, ArcadeMenuData> getArcadeMenus() {
        return info.getArcadeMenus();
    }

    public void updateMenu(ArcadeMenuData data) {
        ArcadeType arcade = data.getArcade();

        getArcadeMenus().put(arcade.id(), data);
        save("info");
    }

    public ArcadeMenuData getArcadeMenu(ArcadeType arcade) {
        ArcadeMenuData data = getArcadeMenus().get(arcade.id());

        if (data == null) {
            data = new ArcadeMenuData(arcade);

            this.updateMenu(data);
        }

        return data;
    }

    public String getArcadeMenuBase64(ArcadeType arcade) {
        return getArcadeMenu(arcade).getBase64();
    }

    // Coins
    public int getCoins() {
        return info.getCoins();
    }

    public void setCoins(int coins) {
        info.setCoins(coins);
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
