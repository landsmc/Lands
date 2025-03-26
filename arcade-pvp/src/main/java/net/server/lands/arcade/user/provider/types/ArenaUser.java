package net.server.lands.arcade.user.provider.types;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.list.arena.objects.controller.KitController;
import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.enums.KitCategory;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.profile.member.type.pvp.stats.DefaultStats;
import net.server.lands.engine.profile.member.type.pvp.stats.asset.DefaultStatsAssets;

@Getter
@Setter
public class ArenaUser extends User {

    private Kit primary, secondary;

    public ArenaUser(PvPMember member, Arena arena) {
        super(member, arena);

        this.primary = KitController.empty();
        this.secondary = KitController.empty();
    }

    public ArcadeStats getStats() {
        return getMember().getStats(ArcadeType.PVP_ARENA);
    }

    public int getInt(DefaultStatsAssets assets) {
        return getStats().getInt(assets.id());
    }

    public void addInt(DefaultStatsAssets assets, int value) {
        getStats().setInt(assets.id(), getInt(assets) + value);
    }

    public void removeInt(DefaultStatsAssets assets, int value) {
        getStats().setInt(assets.id(), getInt(assets) - value);
    }

    public Kit getKit(KitCategory category) {
        return category.equals(KitCategory.PRIMARY) ? primary : secondary;
    }

    public boolean hasPrimary() {
        return primary != null;
    }

    public boolean isNotUsingKit() {
        return hasPrimary() && primary.isEmpty() && hasSecondary() && secondary.isEmpty();
    }

    public boolean hasSecondary() {
        return secondary != null;
    }

    public boolean isUsingKit(Class<? extends Kit> kitClass) {
        return hasPrimary() && kitClass.isAssignableFrom(primary.getClass()) || hasSecondary() && kitClass.isAssignableFrom(secondary.getClass());
    }

    public boolean isUsingKit(Kit kit) {
        if (kit.isEmpty() && hasPrimary() && primary.equals(kit)) return true;

        return isUsingKit(kit.getClass());
    }

    public boolean isUsingKit(Kit kit, KitCategory category) {
        if (kit.isEmpty() && category.equals(KitCategory.PRIMARY) && hasPrimary() && !primary.equals(kit)) return false;
        if (kit.isEmpty() && category.equals(KitCategory.SECONDARY) && hasSecondary() && !secondary.equals(kit)) return false;

        return isUsingKit(kit);
    }
}