package br.lands.dev.arcade.game.list.boxing;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.game.objects.ArcadeStyle;
import br.lands.dev.arcade.user.provider.types.boxing.BoxingUser;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPreset;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageTargetEvent;
import br.lands.dev.engine.event.IgnoreEvent;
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

            sidebar.addRow(team.getCodeId(), " " + user.getColoredName()
                    + ": §7" + user.getHits()
                    + (user.hasCombo() ? " §e(" + user.getComboSequence() + " combo)" : ""));
        }
    }

    @Override
    public void updateTeamStyle(Arena arena, Sidebar sidebar) {
        for (BoxingUser user : arena.getUsers(BoxingUser.class)) {
            TeamPreset team = user.getTeam();

            sidebar.updateRow(team.getCodeId(), " " + user.getColoredName()
                    + ": §7" + user.getHits()
                    + (user.hasCombo() ? " §e(" + user.getComboSequence() + " combo)" : ""));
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

    @EventHandler(ignoreCancelled = true)
    public void onHit(PlayerDamageTargetEvent event) {
        Player damagerPlayer = event.getDamager(), targetPlayer = event.getTarget();

        if (!(isAllowedToReceive(damagerPlayer) && isAllowedToReceive(targetPlayer))) return;

        BoxingUser damager = (BoxingUser) BoxingUser.of(damagerPlayer.getUniqueId()),
                target = (BoxingUser) BoxingUser.of(targetPlayer.getUniqueId());

        damager.setHits(damager.getHits() + 1);
        damager.setComboSequence(damager.getComboSequence() + 1);

        if (target.hasCombo())
            target.setComboSequence(0);

        Arena arena = damager.getArena();

        this.updateTeamStyleAll(arena);

        // Jogador ganhou a partida
        if (damager.win()) {
            arena.setWinner(damager.getTeam());

            arena.setState(RoomState.ENDING);
        }
    }
}
