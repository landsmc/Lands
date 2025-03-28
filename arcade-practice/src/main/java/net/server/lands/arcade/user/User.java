package net.server.lands.arcade.user;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.user.UserModel;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.profile.metadata.tag.Tag;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

@Getter
@Setter
@ToString
public class User extends UserModel {

    private final PracticeMember member;

    private Arena arena;
    private TeamPreset team;

    private ArcadeRoute route;

    // Statistic
    private int kills = 0, assists = 0, xpGain = 0, respawn = 0;

    public User(PracticeMember member, Arena arena, PlayerState state, ArcadeRoute route) {
        super(member.getId(), state);

        this.member = member;
        this.arena = arena;

        this.route = route;
    }

    @Override
    public void handle() {
        Player player = getProfile().player();

        if (arena != null) {
            setSidebar(new Sidebar(player, "§6§l" + Engine.getServerType().name()));

            arena.onEnter(player);
        }
    }

    public void reset() {
        xpGain = 0;
        kills = 0;
    }

    public Arcade getArcade() {
        return arena.getArcade();
    }

    public boolean isProtected() {
        if (!isState(PlayerState.PLAYING)) return true;

        return !arena.isState(RoomState.PLAYING);
    }

    public boolean hasTeam() {
        return team != null;
    }

    public String getColoredName() {
        return (team != null ? team.getColor().toString() : ChatColor.AQUA.toString()) + getProfile().getNickname();
    }

    @Override
    public boolean isPlayer() {
        return Arrays.asList(PlayerState.PLAYING, PlayerState.RESPAWNING, PlayerState.DEAD).contains(getState());
    }

    @Override
    public void setState(PlayerState state) {
        super.setState(state);

        Player player = getProfile().player();

        Arcade arcade = getArcade();

        switch (state) {
            case PLAYING: {
                player.clearPotionEffects();
                player.setFlying(false);
                break;
            }

            case DEAD: {
                setTag(Tag.SPECTATOR.getBuilder());

                player.addPotionEffects(
                        new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3)
                );

                player.setFlying(true);

                player.playSound(Sound.SKELETON_DEATH);
                break;
            }

            case RESPAWNING: {
                int time = arcade.getRespawnTime();

                setRespawn(time);

                player.clearInventory();
                arcade.handleDefaultHotbar(player);

                player.addPotionEffects(
                        new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, (time * 20) + 20, 3)
                );

                player.setFlying(true);

                player.playSound(Sound.BLAZE_DEATH);
                break;
            }

            case SPECTATOR:
            case VANISH: {
                player.setFlying(true);

                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));
                break;
            }
        }
    }
}
