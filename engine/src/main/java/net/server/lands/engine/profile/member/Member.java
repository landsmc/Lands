package net.server.lands.engine.profile.member;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.level.LevelApi;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.MemberInfo;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.NormalStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;

import java.util.Arrays;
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

    // Stats
    public Map<ArcadeType, ArcadeStats> getArcadeStats() {
        return info.getArcadeStats();
    }

    public void addStats(ArcadeStats... statsList) {
        Arrays.asList(statsList).forEach(stats -> getArcadeStats().put(stats.getArcade(), stats));
        updateInfo(info);
    }

    public ArcadeStats getStats(ArcadeType arcade) {
        return getArcadeStats().get(arcade);
    }

    public NormalStats mergeStats(ArcadeType arcade, ArcadeType... arcadesToMerge) {
        NormalStats mergedStats = new NormalStats(arcade);

        for (ArcadeType merge : arcadesToMerge) {
            NormalStats stats = (NormalStats) getStats(merge);

            if (stats == null) continue;

            JsonObject data = stats.getData();

            data.entrySet().forEach(entry -> {
                String id = entry.getKey();

                ArcadeNormalStat stat = ArcadeNormalStat.fromId(id);

                int valueToAdd = entry.getValue().getAsInt();
                int currentValue = mergedStats.getInt(stat);

                mergedStats.setInt(stat, currentValue + valueToAdd);
            });
        }

        return mergedStats;  // Retorna o novo objeto com os valores somados
    }

    public int getLevel(ArcadeType arcade) {
        NormalStats stats = (NormalStats) getStats(arcade);

        return stats != null ? stats.getLevel() : 0;
    }

    public int getXp(ArcadeType arcade) {
        NormalStats stats = (NormalStats) getStats(arcade);

        return stats != null ? stats.getXp() : 0;
    }

    public String getLevelId(ArcadeType arcade) {
        NormalStats stats = (NormalStats) getStats(arcade);

        return stats != null ? stats.getLevelId(getProfile().isUsingFake() ? 0 : stats.getLevel()) : LevelApi.getDefaultLevelColor(0);
    }

    public void updateStats(ArcadeStats stats) {
        getArcadeStats().put(stats.getArcade(), stats);
        updateInfo(info);
    }

    // Economy
    public int getInfoLevelXp() {
        return info.getLevelXp();
    }

    public void setInfoLevelXp(int xp) {
        info.setLevelXp(xp);
        updateInfo(info);
    }

    public void addInfoLevelXp(int xp) {
        if (xp > 0)
            setInfoLevelXp(getInfoLevelXp() + xp);
    }

    public void removeInfoLevelXp(int xp) {
        if (xp > 0 && getInfoLevelXp() >= xp)
            setInfoLevelXp(getInfoLevelXp() - xp);
    }

    public int getCoins() {
        return info.getCoins();
    }

    public void setCoins(int coins) {
        info.setCoins(coins);
        updateInfo(info);
    }

    public void addCoins(int coins) {
        if (coins > 0)
            setCoins(getCoins() + coins);
    }

    public void removeCoins(int coins) {
        if (coins > 0 && getCoins() >= coins)
            setCoins(getCoins() - coins);
    }

    // Level
    public int getInfoLevel() {
        return info.getLevel();
    }

    public void setInfoLevel(int level) {
        info.setLevel(level);
        updateInfo(info);
    }

    public void addInfoLevel() {
        setInfoLevel(getInfoLevel() + 1);
    }

    public String getInfoLevelId() {
        return LevelApi.getDefaultLevelColor(getProfile().isUsingFake() ? 0 : getInfoLevel());
    }
}
