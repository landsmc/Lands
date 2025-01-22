package net.minecraft.nord.pylon.bukkit.user;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.arcade.route.join.Join;
import net.minecraft.nord.pylon.bukkit.api.sidebar.Sidebar;
import net.minecraft.nord.pylon.bukkit.user.combat.Combat;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.profile.metadata.tag.builder.TagBuilder;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Getter
@Setter
public abstract class UserModel {

    @Getter
    private static final Set<UserModel> list = new HashSet<>();

    private Profile profile;
    private Sidebar sidebar;

    private TagBuilder tag;
    private Combat combat = new Combat();

    private Join join;

    public UserModel(UUID id, Join join) {
        this.profile = Pylon.getProfileController().of(id);

        this.tag = profile.getTag();

        this.join = join;

        list.add(this);
    }

    public abstract void handle();

    public static UserModel of(UUID id) {
        return list.stream().filter(user -> user.getProfile().getId().equals(id)).findFirst().orElse(null);
    }

    public static void remove(UUID id) {
        list.removeIf(user -> user.getProfile().getId().equals(id));
    }

    public static boolean has(UUID id) {
        return list.stream().anyMatch(user -> user.getProfile().getId().equals(id));
    }

    public static List<UserModel> list(Predicate<UserModel> filter) {
        return list.stream().filter(filter).collect(Collectors.toList());
    }

    public boolean inCombat() {
        return combat != null && combat.isValid();
    }

    public void setCombat(Player target) {
        if (target == null) return;

        if (combat.isValid() && combat.getTarget().getUniqueId().equals(target.getUniqueId())) return;

        combat.update(target);
    }

    /* Join Methods */
    public boolean isJoin(Join join) {
        return this.join.equals(join);
    }

    public boolean isPlayer() {
        return isJoin(Join.PLAYER);
    }

    public boolean isVanish() {
        return isJoin(Join.VANISH);
    }

    public boolean isSpectator() {
        return isJoin(Join.SPECTATOR);
    }
}
