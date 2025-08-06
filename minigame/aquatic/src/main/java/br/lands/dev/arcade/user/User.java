package br.lands.dev.arcade.user;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.member.type.aquatic.AquaticMember;
import br.lands.dev.engine.account.metadata.tag.Tag;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;

@Getter
@Setter
public class User extends UserModel {

    private final AquaticMember member;

    private ArcadeRoute route;

    private Item lastItem = null;
    private int lives = 3, respawn = 0, xpGain = 0, kills = 0;

    public User(AquaticMember member, Arena arena, ArcadeRoute route, PlayerState state) {
        super(member.getId(), state);

        this.member = member;

        this.route = route;

        setArena(arena);
    }

    public Arena getArena() {
        return (Arena) super.getArena();
    }

    @Override
    public void handle() {
        Player player = getPlayer();

        if (getArena() != null) {
            setSidebar(new Sidebar(player, "§b§l" + Engine.getServerType().getName().toUpperCase()));

            getArena().onEnter(player);
        }
    }

    public void reset() {
        lastItem = null;

        lives = 3;
        xpGain = 0;
        respawn = 0;
        kills = 0;
    }

    public boolean died() {
        return lives <= 0;
    }

    public Arcade getArcade() {
        return getArena().getArcade();
    }

    public boolean isProtected() {
        if (!isState(PlayerState.PLAYING)) return true;

        return !getArena().isState(RoomState.PLAYING);
    }

    public boolean hasLastItem() {
        return lastItem != null;
    }

    public String getColoredName() {
        return (hasTeam() ? getTeam().getColor().toString() : ChatColor.AQUA.toString()) + getAccount().getNickname();
    }

    public void addXp(int xp) {
        this.xpGain += xp;

        member.addXp(xp);
    }

    @Override
    public boolean isPlayer() {
        return Arrays.asList(PlayerState.PLAYING, PlayerState.RESPAWNING, PlayerState.DIED).contains(getState());
    }

    @Override
    public void setState(PlayerState state) {
        super.setState(state);

        Player player = getAccount().player();

        Arcade arcade = getArcade();

        switch (state) {
            case PLAYING: {
                player.clearPotionEffects();
                player.setFlying(false);
                break;
            }

            case DIED: {
                setTag(Tag.SPECTATOR.getBuilder());
                player.getInventory().clear();
                player.getInventory().setArmorContents(null);
                player.addPotionEffects(Arrays.asList(
                        new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3)
                ));

                player.setAllowFlight(true);
                player.setFlying(true);
                player.playSound(player.getLocation(), Sound.SKELETON_DEATH, 1f, 1f);
                getArcade().handleDefaultHotbar(player);
                break;
            }

            case RESPAWNING: {
                int time = arcade.getRespawnTime();

                setRespawn(time);

                player.getInventory().clear();
                player.getInventory().setArmorContents(null);
                arcade.handleDefaultHotbar(player);

                player.addPotionEffects(Arrays.asList(
                        new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, (time * 20) + 20, 3)
                ));

                player.setAllowFlight(true);
                player.setFlying(true);

                player.playSound(player.getLocation(), Sound.BLAZE_DEATH, 1f, 1f);
                break;
            }

            case SPECTATOR:
            case VANISH: {
                player.setAllowFlight(true);
                player.setFlying(true);
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));
                break;
            }
        }
    }
}
