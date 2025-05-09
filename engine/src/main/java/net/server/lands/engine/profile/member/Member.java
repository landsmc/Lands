package net.server.lands.engine.profile.member;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.level.LevelApi;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.MemberInfo;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;
import net.server.lands.engine.profile.member.objects.arcade.level.ArcadeLevel;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.NormalStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.objects.elo.Elo;
import net.server.lands.engine.util.list.JsonUtil;

import java.util.*;
import java.util.stream.Collectors;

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

    // Levels
    public Map<String, ArcadeLevel> getArcadeLevels() {
        return info.getLevels();
    }

    public List<ArcadeLevel> getLevelsList() {
        return new ArrayList<>(getArcadeLevels().values());
    }

    public List<Map.Entry<String, ArcadeLevel>> getHighLevels() {
        return getArcadeLevels().entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().getLevel(), a.getValue().getLevel()))
                .collect(Collectors.toList());
    }

    public List<Map.Entry<String, ArcadeLevel>> getHighLevels(int limit) {
        return getArcadeLevels().entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().getLevel(), a.getValue().getLevel()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public ArcadeLevel getHighLevel() {
        return getArcadeLevels().values().stream()
                .max(Comparator.comparingInt(ArcadeLevel::getLevel))
                .orElse(null); // Retorna null se não houver elementos
    }

    public ArcadeLevel getLevel(ArcadeType arcade) {
        ArcadeLevel level = getArcadeLevels().get(arcade.getNameNonSlot());

        if (level == null) {
            level = new ArcadeLevel();

            getArcadeLevels().put(arcade.getNameNonSlot(), level);
            updateInfo(info);
        }

        return level;
    }

    public int getMinXpLevel() {
        return 50;
    }

    public void addLevelXp(ArcadeType arcade, int xp) {
        ArcadeLevel level = getLevel(arcade);

        level.addXp(xp);

        int minXp = getMinXpLevel();

        if (level.getXp() >= minXp) {
            level.setXp(0);
            level.addLevel();
        }

        getArcadeLevels().put(arcade.getNameNonSlot(), level);
        updateInfo(info);
    }

    public void removeLevelXp(ArcadeType arcade, int xp) {
        ArcadeLevel level = getLevel(arcade);

        level.removeXp(xp);

        getArcadeLevels().put(arcade.getNameNonSlot(), level);
        updateInfo(info);
    }

    public int getLevelAsInt(ArcadeType arcade) {
        return getLevel(arcade).getLevel();
    }

    public String getLevelId(ArcadeType arcade) {
        ArcadeLevel level = getLevel(arcade);

        return level.id(getProfile().isUsingFake() ? 0 : level.getLevel());
    }

    public String getLevelId() {
        if (isLevelToShow(ArcadeType.NONE)) return "";

        ArcadeLevel level = getLevel(getLevelToShow());

        return level.id(getProfile().isUsingFake() ? 0 : level.getLevel()) + " §7(" + getLevelToShow().getName() + ")";
    }

    public String getNextLevelId() {
        return LevelApi.getDefaultLevelColor(getInfoLevel() + 1);
    }

    public void updateLevel(ArcadeType arcade, ArcadeLevel level) {
        getArcadeLevels().put(arcade.getNameNonSlot(), level);
        updateInfo(info);
    }

    // Stats
    public Map<ArcadeType, ArcadeStats> getArcadeStats() {
        return info.getArcadeStats();
    }

    public List<ArcadeStats> getArcadeStatsList() {
        return new ArrayList<>(getArcadeStats().values());
    }

    public boolean hasStats(ArcadeType arcade) {
        return getArcadeStats().containsKey(arcade);
    }

    public void addStats(ArcadeStats... statsList) {
        Arrays.asList(statsList).forEach(stats -> getArcadeStats().put(stats.getArcade(), stats));
    }

    public ArcadeStats getStats(ArcadeType arcade) {
        ArcadeStats stats = getArcadeStats().get(arcade);

        if (stats == null) {
            stats = new NormalStats(arcade);

            getArcadeStats().put(arcade, stats);
            updateInfo(info);
        }

        return stats;
    }

    public ArcadeStats getStatsWithMerge(ArcadeType arcade) {
        ArcadeStats stats = new ArcadeStats(arcade, getStats(arcade).getData());

        // Buscando arcades similares
        List<ArcadeType> similarList = ArcadeType.list(search -> arcade != search && arcade.getNameNonSlot().equalsIgnoreCase(search.getNameNonSlot()));

        for (ArcadeType similar : similarList) {
            ArcadeStats similarStats = getStats(similar);

            JsonObject data = similarStats.getData();

            data.entrySet().forEach(entry -> {
                String key = entry.getKey();

                JsonElement value = entry.getValue();

                if (JsonUtil.isInt(value)) {
                    int current = stats.getInt(key);
                    int amount = value.getAsInt();

                    stats.setInt(key, current + amount);
                }
            });
        }

        return stats;
    }

    public List<ArcadeStats> getMorePlayedStats() {

        PriorityQueue<ArcadeStats> queue = new PriorityQueue<>(
                Comparator.comparingInt(s -> -s.getInt(ArcadeNormalStat.MATCHES))
        );

        getArcadeStatsList().forEach(queue::offer);

        List<ArcadeStats> morePlayed = new ArrayList<>();

        Set<String> added = new HashSet<>();

        while (!queue.isEmpty() && morePlayed.size() < 2) {
            ArcadeStats stats = queue.poll();

            String name = stats.getArcade().getNameNonSlot();

            if (!added.contains(name)) {
                morePlayed.add(stats);
                added.add(name);
            }
        }

        return morePlayed;
    }

    public ArcadeType getLevelToShow() {
        return info.getLevelToShow();
    }

    public boolean isLevelToShow(ArcadeType levelToShow) {
        return getLevelToShow().isSimilar(levelToShow);
    }

    public void setLevelToShow(ArcadeType levelToShow) {
        info.setLevelToShow(levelToShow);
        updateInfo(info);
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
        if (xp > 0) {
            int xpToAdd = getInfoLevelXp() + xp;

            if (xpToAdd >= getMinXpLevel()) {
                xpToAdd = 0;

                setInfoLevel(getInfoLevel() + 1);
            }

            setInfoLevelXp(xpToAdd);
        }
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

    /* --------------------------------
     Métodos relacionados a Elo
  -------------------------------- */
    public void checkEloProgress() {
        // Implementar lógica de progresso de Elo
    }

    public Elo getElo() {
        return info.getElo();
    }

    public Elo getNextElo() {
        return getElo() != Elo.IMMORTAL ? Elo.values()[getElo().ordinal() + 1] : null;
    }

    public void setEloXp(int eloXp) {
        if (eloXp >= 0) {
            info.setEloXp(eloXp);
            updateInfo(info);
        }
    }

    public int getEloXp() {
        return info.getEloXp();
    }

    public void checkElo(int xp) {
        Elo elo = getElo();

        if (elo.isHighest()) return;

        Elo next = getNextElo();

        if (getEloXp() + xp >= next.getMinXp()) {
            getProfile().sendGlobal("§eVocê acabou de subir de patente! A sua patente nova é " + next.getFullName() + "§e!");

            info.setElo(next);
            updateInfo(info);
        }
    }

    public void addEloXp(int xp) {
        if (xp > 0) {
            setEloXp(getEloXp() + xp);
            checkElo(xp);
        }
    }

    public void removeEloXp(int xp) {
        if (xp > 0 && getEloXp() >= xp) {
            setEloXp(getEloXp() - xp);
        }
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
