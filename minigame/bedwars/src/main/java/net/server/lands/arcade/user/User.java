package net.server.lands.arcade.user;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.team.Team;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class User extends UserModel {

    private final BedMember member;

    private Arena arena;
    private ArcadeRoute route;

    private Team team;

    private int respawn, xpEarned, kills, deaths, beds, finalKills;
    private long protection = -1L;

    public User(BedMember member, Arena arena, ArcadeRoute route) {
        super(member.getId(), route.getState());

        this.member = member;
        this.arena = arena;

        this.route = route;
    }

    @Override
    public void handle() {
        Player player = getPlayer();

        if (player != null && arena != null) {
            setSidebar(new Sidebar(player, "§6§l" + Engine.getServerType().getName().toUpperCase()));

            arena.onEnter(player);
        }
    }

    @Override
    public void setState(PlayerState state) {
        super.setState(state);

        Player player = getPlayer();

        switch (state) {
            case PLAYING -> {
                this.protection = System.currentTimeMillis() + TimeUnit.MILLISECONDS.toMillis(1500);

                player.clearPotionEffects();

                player.setHealth(player.getMaxHealth());
                player.setFlying(false);
            }

            case DIED -> {
                player.clearPotionEffects();

                player.setHealth(player.getMaxHealth());
                player.setFlying(true);

                player.addPotionEffects(
                        new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));

                player.playSound(Sound.BLAZE_DEATH);
            }

            case RESPAWNING -> {
                this.respawn = 5;

                player.clearInventory();
                player.clearPotionEffects();

                player.setHealth(player.getMaxHealth());

                player.setFlying(true);

                player.addPotionEffects(
                        new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));

                player.playSound(Sound.BLAZE_DEATH);
            }
        }
    }

    public boolean hasProtection() {
        return protection > -1L && protection > System.currentTimeMillis();
    }

    public boolean isProtected() {
        if (!isState(PlayerState.PLAYING)) return true;

        if (hasProtection()) return true;

        return !arena.isState(RoomState.PLAYING);
    }

    public Arcade getArcade() {
        return arena.getArcade();
    }

    // Métodos de estatísticas

    public void setKills() {
        this.kills++;


    }
}
