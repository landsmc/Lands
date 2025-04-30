package net.server.lands.arcade.user;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.context.UserContext;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedOre;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedShop;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.BedWarsItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.stats.BedStats;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.concurrent.TimeUnit;

@Getter
@Setter
public class User extends UserModel {

    private final BedMember member;
    private UserContext context;

    private ArcadeRoute route;
    private int respawnTime;

    public User(BedMember member, Arena arena, ArcadeRoute route) {
        super(member.getId(), route.getState());

        this.member = member;

        this.route = route;

        this.context = new UserContext();

        setArena(arena);
    }

    public Arena getArena() {
        return (Arena) super.getArena();
    }

    @Override
    public void handle() {
        Player player = getProfile().player();

        setSidebar(new Sidebar(player, "§b§lBED WARS"));

        if (getArena() != null)
            getArena().onEnter(player);
    }

    public void reset() {
        setContext(new UserContext());
    }

    public Arcade getArcade() {
        return getArena().getArcade();
    }

    public Team getTeam() {
        return (Team) super.getTeam();
    }

    public void setSuperState(PlayerState state) {
        super.setState(state);
    }

    @Override
    public void setState(PlayerState state) {
        super.setState(state);

        Player player = getPlayer();

        switch (state) {
            case RESPAWNING -> {
                player.clearInventory();
                player.clearPotionEffects();

                player.setHealth(player.getMaxHealth());

                player.setFlying(true);

                player.addPotionEffects(new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));

                player.playSound(Sound.ZOMBIE_UNFECT, 2, 2);

                setRespawnTime(5);
            }

            case DIED -> {
                player.clearPotionEffects();

                player.setHealth(player.getMaxHealth());
                player.setFlying(true);

                player.addPotionEffects(new PotionEffect(PotionEffectType.BLINDNESS, 45, 3),
                        new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));

                player.playSound(Sound.ZOMBIE_UNFECT, 2, 2);
            }

            default -> {
                context.setProtectionTime(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(1) + TimeUnit.MILLISECONDS.toMillis(5));

                player.clearPotionEffects();

                player.setHealth(player.getMaxHealth());
                player.setFlying(false);
            }
        }
    }

    public boolean isProtected() {
        if (!isPlayer() || !isState(PlayerState.PLAYING)) return true;

        if (context.getProtectionTime() > -1L && context.getProtectionTime() > System.currentTimeMillis()) return true;

        return !getArena().isState(RoomState.PLAYING);
    }

    public boolean isImmuneTraps() {
        return context.getMilkTime() > System.currentTimeMillis();
    }

    public int getXpGain() {
        return context.getXpGain();
    }

    public void setXpGain(int xpGain) {
        if (getArena().isType(RoomType.CASUAL))
            member.addInfoLevelXp(xpGain);
        else
            member.addEloXp(xpGain);

        context.setXpGain(getXpGain() + xpGain);
    }

    /* Stats */
    public int getKills() {
        return context.getKills();
    }

    public int getDeaths() {
        return context.getDeaths();
    }

    public int getFinalKill() {
        return context.getFinalKill();
    }

    public int getBedDestruction() {
        return context.getBedDestruction();
    }

    public void setKills() {
        context.setKills(getKills() + 1);

        BedStats stats = member.getStats(getArcade().getType(), getArena().getType());

        if (stats != null) {
            stats.setKills();

            member.updateStats(stats);
        }
    }

    public void setDeaths() {
        context.setDeaths(getDeaths() + 1);

        BedStats stats = member.getStats(getArcade().getType(), getArena().getType());

        if (stats != null) {
            stats.setDeaths();

            member.updateStats(stats);
        }
    }

    public void setMatches() {
        BedStats stats = member.getStats(getArcade().getType(), getArena().getType());

        if (stats != null) {
            stats.setMatches();

            member.updateStats(stats);
        }
    }

    public void setFinalKill() {
        context.setFinalKill(getFinalKill() + 1);

        BedStats stats = member.getStats(getArcade().getType(), getArena().getType());

        if (stats != null) {
            stats.setFinalKill();

            member.updateStats(stats);
        }
    }

    public void setBedDestruction() {
        context.setBedDestruction(getBedDestruction() + 1);

        BedStats stats = member.getStats(getArcade().getType(), getArena().getType());

        if (stats != null) {
            stats.setBedDestruction();

            member.updateStats(stats);
        }
    }

    /* Item Methods */
    public boolean canBuyItem(BedWarsItem item) {
        return BukkitUtil.getItemAmount(getPlayer(), item.getOre().getMaterial()) >= item.getPrice();
    }

    public int getRemainingOre(BedWarsItem item) {
        return item.getPrice() - BukkitUtil.getItemAmount(getPlayer(), item.getOre().getMaterial());
    }

    public void removeOre(BedWarsItem item) {
        BukkitUtil.removeItemByAmount(getPlayer(), item.getOre().getMaterial(), item.getPrice());
    }

    public int getRemainingOre(BedOre ore, int price) {
        return price - BukkitUtil.getItemAmount(getPlayer(), ore.getMaterial());
    }

    public void removeOre(BedOre ore, int price) {
        BukkitUtil.removeItemByAmount(getPlayer(), ore.getMaterial(), price);
    }

    public boolean hasTool(BedWarsItem item) {
        if (!item.isType(BedShop.TOOLS)) return false;

        BedWarsItem pickaxe = context.getPickaxeItem(),
                axe = context.getAxeItem();

        return item.isToolPickaxe() && item.isInferior(pickaxe) || item.isToolAxe() && item.isInferior(axe);
    }

    public boolean hasArmor(BedWarsItem item) {
        if (!item.isType(BedShop.ARMOR)) return false;

        BedWarsItem armor = context.getArmorItem();

        return armor != null && armor.isType(BedShop.ARMOR) && armor.ordinal() >= item.ordinal();
    }
}
