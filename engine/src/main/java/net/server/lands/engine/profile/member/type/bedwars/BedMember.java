package net.server.lands.engine.profile.member.type.bedwars;

import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.level.LevelApi;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.BedWarsItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.BedMenuMetadata;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.item.BedItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.menu.type.BedMenuType;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.BedMetadata;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.BedCollectible;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.BedCollectibleController;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.profile.ProfileType;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.share.ShareType;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.stats.BedStats;
import net.server.lands.engine.server.enums.ServerType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public class BedMember extends Member {

    private BedMetadata metadata;

    public BedMember(UUID id) {
        super(id);

        BedMetadata metadata = new BedMetadata();

        /* Adicionar estatísticas */
        ArcadeType.fromServer(ServerType.BEDWARS).forEach(arcade -> {
            if (!arcade.name().contains("VERSUS")) {
                for (RoomType type : RoomType.values())
                    metadata.getStatsList().add(new BedStats(arcade, type));
            } else
                metadata.getStatsList().add(new BedStats(arcade, RoomType.CASUAL));

        });

        /* Adicionar inventários */
        BedMenuType.list().forEach(type -> metadata.getMenus().add(new BedMenuMetadata(type)));

        /* Setar o "Nenhuma" como padrão */
        BedCollectibleType.list().forEach(type -> {
            BedCollectible none = BedCollectibleController.of("Nenhuma", type);

            if (none != null)
                metadata.getCollectibles().put(type, none.getName().toLowerCase());
        });

        this.metadata = metadata;
    }

    @Override
    public void save(String... fields) {
        for (String field : fields)
            Engine.getBedData().update(this, field);
    }

    @Override
    public String getLevelId() {
        return LevelApi.getDefaultLevelColor(getInfoLevel());
    }

    @Override
    public int getMinXpLevel() {
        return 15000;
    }

    /* Metadata */
    public void saveMetadata(BedMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }

    /* Estatísticas */
    public List<BedStats> getStatsList() {
        return metadata.getStatsList();
    }

    public List<BedStats> getStatsByArcade(ArcadeType arcade) {
        return getStatsList().stream()
                .filter(stats -> stats.getArcade().equals(arcade))
                .collect(Collectors.toList());
    }

    public BedStats getStats(ArcadeType arcade, RoomType type) {
        Stream<BedStats> stream = getStatsList().stream()
                .filter(search -> search.getArcade().equals(arcade));

        if (!arcade.name().contains("VERSUS"))
            stream = stream.filter(search -> search.getType().equals(type));

        BedStats stats = stream.findFirst().orElse(null);

        if (stats == null) {
            stats = new BedStats(arcade, type);

            getStatsList().add(stats);
            saveMetadata(metadata);
        }

        return stats;
    }

    public void updateStats(BedStats stats) {
        int indexOf = getStatsList().indexOf(stats);

        if (indexOf >= 0) {
            getStatsList().set(indexOf, stats);

            saveMetadata(metadata);
        }
    }

    public int getTotalMatches() {
        return getStatsList().stream().mapToInt(BedStats::getMatches).sum();
    }

    public int getTotalWins() {
        return getStatsList().stream().mapToInt(BedStats::getWins).sum();
    }

    public int getTotalWins(ArcadeType arcade) {
        return getStatsList().stream().filter(stats -> stats.getArcade().equals(arcade)).mapToInt(BedStats::getWins).sum();
    }

    public int getTotalWinstreak(ArcadeType arcade) {
        return getStatsList().stream().filter(stats -> stats.getArcade().equals(arcade)).mapToInt(BedStats::getWinStreak).sum();
    }

    public int getTotalDefeats() {
        return getStatsList().stream().mapToInt(BedStats::getDefeats).sum();
    }

    public int getTotalAssists() {
        return getStatsList().stream().mapToInt(BedStats::getAssists).sum();
    }

    public int getTotalKills() {
        return getStatsList().stream().mapToInt(BedStats::getKills).sum();
    }

    public int getTotalFinalKills() {
        return getStatsList().stream().mapToInt(BedStats::getFinalKills).sum();
    }

    public int getTotalBedDestruction() {
        return getStatsList().stream().mapToInt(BedStats::getBedDestruction).sum();
    }

    public int getTotalWinstreak() {
        return getStatsList().stream().mapToInt(BedStats::getWinStreak).sum();
    }

    public int getTotalHighWinstreak() {
        return getStatsList().stream().mapToInt(BedStats::getHighWinStreak).sum();
    }

    public void setProfile(ProfileType profile) {
        metadata.setProfile(profile);
        saveMetadata(metadata);
    }

    public boolean isProfile(ProfileType profile) {
        return metadata.getProfile().equals(profile);
    }

    public void setShare(ShareType share) {
        metadata.setShare(share);
        saveMetadata(metadata);
    }

    public boolean isShare(ShareType share) {
        return metadata.getShare().equals(share);
    }

    public boolean checkShare(Profile target) {
        Profile profile = getProfile();

        if (profile == null) return false;

        switch (metadata.getShare()) {
            case MEDIUM: {
                // Amigos, membros da party, ou do clan.

                return profile.isFriend(target.getId())
                        || profile.hasParty() && profile.getParty().isUser(target.getId())
                        || profile.hasClan() && profile.getClan().isUser(target.getId());
            }
            case HARD: {
                // Somente os amigos podem compartilhar
                return profile.isFriend(target.getId());
            }
            case MAX:
                // Ninguém pode compartilhar
                return false;
            default:
                // Todos podem compartilhar
                return true;
        }
    }

    /* Custom Menu */
    public List<BedMenuMetadata> getMetadataMenus() {
        return metadata.getMenus();
    }

    public BedMenuMetadata getMenu(BedMenuType type) {
        return getMetadataMenus().stream().filter(menu -> menu.getType().equals(type)).findFirst().orElse(null);
    }

    public void updateMenu(BedMenuMetadata menu) {
        int indexOf = getMetadataMenus().indexOf(menu);

        if (indexOf >= 0) {
            getMetadataMenus().set(getMetadataMenus().indexOf(menu), menu);
            saveMetadata(metadata);
        }
    }

    public void removeFavoriteItem(BedWarsItem item) {
        BedMenuMetadata menu = getMenu(BedMenuType.FAVORITE);

        if (menu != null) {
            menu.getItemList().removeIf(search -> search.getName().equalsIgnoreCase(item.getName()));
            updateMenu(menu);
        }
    }

    public void setFavoriteItem(int slot, BedWarsItem item) {
        BedMenuMetadata menu = getMenu(BedMenuType.FAVORITE);

        if (menu != null) {
            menu.getItemList().add(new BedItem(slot, item.getName().toLowerCase()));
            updateMenu(menu);
        }
    }

    public boolean isFavoriteItem(BedWarsItem item) {
        return getMenu(BedMenuType.FAVORITE).getItemList().stream().anyMatch(search -> search.getName().equalsIgnoreCase(item.getName()));
    }

    /* Collectibles */
    public List<BedCollectible> getCollectibles() {
        return BedCollectibleController.list(collectible -> collectible.hasPermission(getProfile()));
    }

    public BedCollectible getCollectible(BedCollectibleType type, String name) {
        return getCollectibles(type).stream()
                .filter(collectible -> collectible.getClass().getSimpleName().equalsIgnoreCase(name) || collectible.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public BedCollectible getRandomCollectible(BedCollectibleType type) {
        List<BedCollectible> list = getCollectibles(type)
                .stream()
                .filter(collectible -> !(collectible.getName().equalsIgnoreCase("Nenhuma")
                        || collectible.getName().equalsIgnoreCase("Padrão")
                        || collectible.getName().equalsIgnoreCase("Aleatório")))
                .toList();

        return list.get(Engine.getRandom().nextInt(list.size()));
    }

    public List<BedCollectible> getCollectibles(BedCollectibleType type) {
        return getCollectibles().stream().filter(collectible -> collectible.getRarity() == null || collectible.getType().equals(type)).collect(Collectors.toList());
    }

    public int getCollectibleCount(BedCollectibleType type) {
        return (int) getCollectibles(type).stream().filter(collectible -> collectible.getRarity() != null).count();
    }

    public List<BedCollectible> getActiveCollectibles() {
        List<BedCollectible> list = new ArrayList<>();

        metadata.getCollectibles().forEach((type, name) -> {
            BedCollectible collectible = BedCollectibleController.of(name, type);

            if (collectible != null)
                list.add(collectible);
        });

        return list;
    }

    public BedCollectible getActiveCollectible(BedCollectibleType type) {
        return getActiveCollectibles().stream().filter(collectible -> collectible.getType().equals(type)).findFirst().orElse(null);
    }

    public boolean isActivateCollectible(BedCollectible collectible) {
        return getActiveCollectibles().stream().anyMatch(search -> search.getType().equals(collectible.getType()) && search.getName().equalsIgnoreCase(collectible.getName()));
    }

    public void setCollectible(BedCollectible collectible) {
        getActiveCollectibles().removeIf(search -> search.getType().equals(collectible.getType()));

        metadata.getCollectibles().put(collectible.getType(), collectible.getName().toLowerCase());
        saveMetadata(metadata);
    }

}
