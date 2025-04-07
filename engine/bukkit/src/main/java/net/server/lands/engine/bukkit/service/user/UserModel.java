package net.server.lands.engine.bukkit.service.user;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.user.combat.Combat;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Getter
@Setter
@ToString
public abstract class UserModel {

    @Getter
    private static final Set<UserModel> list = new HashSet<>();

    private Profile profile;
    private Sidebar sidebar;

    private TagBuilder tag;
    private Combat combat = new Combat();

    private PlayerState state;

    public UserModel(UUID id, PlayerState state) {
        this.profile = Engine.getProfileController().of(id);

        this.tag = profile.getTag();
        this.state = state;

        list.add(this);
    }

    public abstract void handle();

    public static UserModel of(UUID id) {
        return list.stream().filter(user -> user.getProfile().getId().equals(id)).findFirst().orElse(null);
    }

    public static UserModel of(String name) {
        return list.stream().filter(user -> user.getProfile().getNickname().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public static boolean remove(UUID id) {
        return list.removeIf(user -> user.getProfile().getId().equals(id));
    }

    public static boolean has(UUID id) {
        return list.stream().anyMatch(user -> user.getProfile().getId().equals(id));
    }

    public static List<UserModel> list(Predicate<UserModel> filter) {
        return list.stream().filter(filter).collect(Collectors.toList());
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(getProfile().getId());
    }

    public <T extends Member> T getMember(Class<T> generic) {
        return Engine.getMemberController().of(profile.getId(), generic);
    }

    public Member getMember(ServerType server) {
        return Engine.getMemberController().of(profile.getId(), server);
    }

    public boolean inCombat() {
        return combat != null && combat.isValid();
    }

    public void setCombat(Player target) {
        if (target == null) {
            combat = new Combat();
            return;
        }

        if (combat.isValid() && combat.getTarget().getUniqueId().equals(target.getUniqueId())) return;

        combat.update(target);
    }

    /* Join Methods */
    public void setOnlyState(PlayerState state) {
        this.state = state;
    }

    public boolean isState(PlayerState state) {
        return this.state.equals(state);
    }

    public boolean isPlayer() {
        return isState(PlayerState.PLAYING);
    }

    public boolean isVanish() {
        return isState(PlayerState.VANISH);
    }

    public boolean isSpectator() {
        return isState(PlayerState.SPECTATOR);
    }
}
