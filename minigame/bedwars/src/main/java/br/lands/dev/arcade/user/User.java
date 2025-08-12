package br.lands.dev.arcade.user;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.structure.team.Team;
import br.lands.dev.arcade.user.context.UserContext;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedShop;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.stats.BedStats;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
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

    private boolean firstLogin = true;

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
        Player player = getAccount().player();

        setSidebar(new Sidebar(player, "§b§lBED WARS"));

        if (getArena() != null)
            getArena().onEnter(player);

        this.firstLogin = false;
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

    @Override
    public void setState(PlayerState state) {
        super.setState(state);

        Player player = getPlayer();

        switch (state) {
            case RESPAWNING -> {
                player.getInventory().clear();
                player.getInventory().setArmorContents(null);

                for (PotionEffect effect : player.getActivePotionEffects())
                    player.removePotionEffect(effect.getType());

                player.setHealth(player.getMaxHealth());
                player.setAllowFlight(true);
                player.setFlying(true);

                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 45, 3));
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));

                player.playSound(player.getLocation(), Sound.ZOMBIE_UNFECT, 2, 2);

                setRespawnTime(5);
            }

            case DIED -> {
                for (PotionEffect effect : player.getActivePotionEffects())
                    player.removePotionEffect(effect.getType());

                player.setHealth(player.getMaxHealth());
                player.setAllowFlight(true);
                player.setFlying(true);

                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 45, 3));
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 3));

                player.playSound(player.getLocation(), Sound.ZOMBIE_UNFECT, 2, 2);
            }

            case VANISH, SPECTATOR -> {
                for (PotionEffect effect : player.getActivePotionEffects())
                    player.removePotionEffect(effect.getType());

                player.setHealth(player.getMaxHealth());
                player.setAllowFlight(true);
                player.setFlying(true);
            }

            default -> {
                context.setProtectionTime(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(1) + TimeUnit.MILLISECONDS.toMillis(5));

                for (PotionEffect effect : player.getActivePotionEffects())
                    player.removePotionEffect(effect.getType());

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

    /**
     * Verifica se o jogador está segurando o item especial do BedWars.
     *
     * @param item Item especial do BedWars.
     * @return true se o jogador estiver segurando o item, false caso contrário.
     */
    public boolean isHoldingItem(BedWarsItem item) {

        ItemStack hand = getPlayer().getItemInHand();

        return hand != null && hand.isSimilar(item.getStack());
    }

    /**
     *
     * @return Retorna o item especial do BedWars que estiver nas mãos do jogador.
     */
    public BedWarsItem getHoldingItem() {

        ItemStack hand = getPlayer().getItemInHand();

        if (hand == null || hand.getType().equals(Material.AIR)) return null;

        return BedWarsItem.of(hand);

    }

    public boolean hasTool(BedWarsItem item) {
        if (!item.isType(BedShop.TOOLS)) return false;

        BedWarsItem pickaxe = context.getPickaxeItem(),
                axe = context.getAxeItem();

        return item.isPickaxe() && item.isInferior(pickaxe) || item.isAxe() && item.isInferior(axe);
    }

    public boolean hasArmor(BedWarsItem item) {
        if (!item.isType(BedShop.ARMOR)) return false;

        BedWarsItem armor = context.getArmorItem();

        return armor != null && armor.isType(BedShop.ARMOR) && armor.ordinal() >= item.ordinal();
    }
}
