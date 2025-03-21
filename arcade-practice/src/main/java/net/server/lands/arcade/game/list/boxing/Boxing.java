package net.server.lands.arcade.game.list.boxing;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.objects.ArcadeStyle;
import net.server.lands.arcade.user.provider.types.boxing.BoxingUser;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import net.server.lands.engine.event.IgnoreEvent;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

@IgnoreEvent
public class Boxing extends Arcade {

    public Boxing(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PRACTICE_BOXING_1V1, mapSource, minRooms, maxRooms);

        setStyle(ArcadeStyle.POINT);
    }

    @Override
    public void handleTeamStyle(Arena arena, Sidebar sidebar) {
        sidebar.addRow("boxing", "§eLutadores:");

        for (BoxingUser user : arena.getUsers(BoxingUser.class)) {
            TeamPreset team = user.getTeam();

            sidebar.addRow(team.getCodeId(), " " + user.getColoredName() + ": §7" + user.getHits());
        }

        sidebar.blankRow();
    }

    @Override
    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (BoxingUser user : arena.getUsers(BoxingUser.class)) {
            TeamPreset team = user.getTeam();

            sidebar.updateRow(team.getCodeId(), " " + user.getColoredName() + ": §7" + user.getHits());
        }
    }

    @Override
    public void handleHotbar(Player player, Arena arena) {
        if (arena.isReady(player)) {

            player.clearInventory();
            player.clearPotionEffects();

            player.getInventory().setItem(0, Item.of(Material.DIAMOND_SWORD)
                    .enchantment(Enchantment.DAMAGE_ALL, 1));

            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1));
        } else
            handleDefaultHotbar(player);
    }

    @EventHandler
    public void onHit(PlayerDamageTargetEvent event) {
        Player damager = event.getDamager(), target = event.getTarget();

        if (!(isAllowedToReceive(damager) && isAllowedToReceive(target))) return;

        BoxingUser user = (BoxingUser) BoxingUser.of(damager.getUniqueId());

        user.setHits(user.getHits() + 1);

        Arena arena = user.getArena();

        this.updateTeamStyleAll(arena);

        // Jogador ganhou a partida
        if (user.win()) {
            arena.setWinner(user.getTeam());

            arena.setState(RoomState.ENDING);
        }
    }
}
