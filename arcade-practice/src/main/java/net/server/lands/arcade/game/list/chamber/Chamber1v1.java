package net.server.lands.arcade.game.list.chamber;

import com.google.common.collect.ImmutableList;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ArcadeStyle;
import net.server.lands.engine.api.arcade.objects.death.DeathStyle;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.types.chamber.ChamberUser;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.cooldown.Cooldown;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.event.list.player.objects.PlayerCooldownEndEvent;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;

import static net.server.lands.arcade.game.list.chamber.assets.ChamberAssets.ARROW_COOLDOWN_KEY;

@IgnoreEvent
public class Chamber1v1 extends Arcade {

    private static final List<String> ARROW_HIT_MESSAGES = ImmutableList.of(
            "foi atingido por",
            "tomou uma flechada de",
            "recebeu um headshot de"
    );

    public Chamber1v1(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_CHAMBER_1V1, mapSource, minRooms, maxRooms);

        setStyle(ArcadeStyle.POINT);
    }

    @Override
    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        sidebar.addRow("lives", "§eVidas:");

        for (ChamberUser user : arena.getUsers(ChamberUser.class)) {

            TeamPreset team = user.getTeam();

            if (team == null) continue;

            sidebar.addRow(team.getCodeId(), user.getColoredName() + ": §7" + user.getLives() + "§c" + Constant.HEART_SYMBOL);
        }
    }

    @Override
    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (ChamberUser user : arena.getUsers(ChamberUser.class)) {

            TeamPreset team = user.getTeam();

            if (team == null) continue;

            sidebar.updateRow(team.getCodeId(), user.getColoredName() + ": §7" + user.getLives() + "§c" + Constant.HEART_SYMBOL);
        }
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {
            User user = (User) User.of(player.getUniqueId());

            PlayerInventory inv = player.getInventory();

            inv.clear();

            BukkitUtil.sendLeatherArmor(player, user.getTeam().getRgb());

            inv.setItem(0, new Item(Material.WOOD_SWORD).unbreakable());
            inv.setItem(1, new Item(Material.BOW).unbreakable());

            inv.setItem(2, new Item(Material.ARROW));
        } else
            handleDefaultHotbar(player);
    }

    @Override
    public void handlePoint(Arena arena, User userObj, User shooterObj, DeathStyle death) {
        if (!(userObj instanceof ChamberUser && shooterObj instanceof ChamberUser)) return;

        ChamberUser user = (ChamberUser) userObj,
                shooter = (ChamberUser) shooterObj;

        this.updateTeamStyleAll(arena);

        if (user.died()) {
            arena.setWinner(shooter.getTeam());

            arena.setState(RoomState.ENDING);

            user.setState(PlayerState.DIED);
            arena.pullBack(user.getPlayer());
        } else {
            user.setState(PlayerState.RESPAWNING);

            arena.hideAndShow(user);

            shooterObj.getPlayer().playSound(Sound.SUCCESSFUL_HIT);
        }

        // Diminuir vida do recebedor
        user.setLives(user.getLives() - 1);
    }

    @EventHandler
    public void onArrowCooldownEnd(PlayerCooldownEndEvent event) {
        Player player = event.getPlayer();

        Cooldown cooldown = event.getCooldown();

        if (isAllowedToReceive(player) && cooldown.getName().equalsIgnoreCase(ARROW_COOLDOWN_KEY)) {
            player.getInventory().addItem(Item.of(Material.ARROW));

            player.playSound(Sound.ARROW_HIT);
        }
    }

    @EventHandler
    public void onArrowLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();

        if (projectile instanceof Arrow && projectile.getShooter() instanceof Player) {
            Player shooter = (Player) projectile.getShooter();

            if (isAllowedToReceive(shooter)) {
                Arena arena = (Arena) getArena(shooter.getWorld());

                if (!arena.isState(RoomState.PLAYING)) {
                    event.setCancelled(true);
                    return;
                }

                shooter.getInventory().remove(Material.ARROW);

                BukkitEngine.getManager().getCooldown().addCooldown(shooter.getUniqueId(), ARROW_COOLDOWN_KEY, 3);
            }
        }
    }

    @EventHandler
    public void onArrowHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        projectile.remove();

        if (projectile instanceof Arrow && projectile.getShooter() instanceof Player) {
            Player shooter = (Player) projectile.getShooter();

            if (event.getHitEntity() instanceof Player) {
                Player receiver = (Player) event.getHitEntity();

                if (!(isAllowedToReceive(shooter) || isAllowedToReceive(receiver)) || receiver.equals(shooter))
                    return;

                ChamberUser shooterUser = (ChamberUser) User.of(shooter.getUniqueId()),
                        receiverUser = (ChamberUser) User.of(receiver.getUniqueId());

                if (shooterUser.getTeam().equals(receiverUser.getTeam())) return;

                Arena arena = shooterUser.getArena();

                if (arena.equals(receiverUser.getArena()) && arena.isState(RoomState.PLAYING)) {

                    String arrowMessage = ARROW_HIT_MESSAGES.get(Engine.getRandom().nextInt(ARROW_HIT_MESSAGES.size()));

                    arena.send(receiverUser.getTeam().getColor() + receiver.getName()
                            + "§e " + arrowMessage + " " + shooterUser.getColoredName() + "§e.");

                    handlePoint(arena, receiverUser, shooterUser, DeathStyle.ENTITY);
                }
            }
        }
    }
}
