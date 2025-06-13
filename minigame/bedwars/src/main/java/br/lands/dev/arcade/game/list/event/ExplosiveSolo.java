package br.lands.dev.arcade.game.list.event;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.BedWarsItem;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ExplosiveSolo extends Arcade {

    public ExplosiveSolo(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.BEDWARS_EVENT_EXPLOSIVE_SOLO, mapSource, minRooms, maxRooms);
    }

    public ItemStack[] getExplosiveItems() {
        return new ItemStack[]{
                BedWarsItem.UTIL_FIREBALL.getStack(),
                BedWarsItem.UTIL_TNT.getStack()
        };
    }

    @Override
    public void handleHotbar(User user) {
        super.handleHotbar(user);

        Arena arena = user.getArena();

        if (arena.isState(RoomState.PLAYING) && user.isPlayer()) {
            Player player = user.getPlayer();

            player.getInventory().addItem(getExplosiveItems());
        }
    }

    @Override
    public void handleDeath(Arena arena, User user, User killer, DeathCause cause) {
        super.handleDeath(arena, user, killer, cause);

        if (arena.isState(RoomState.PLAYING) && killer != null) {

            Player player = killer.getPlayer();

            if (player != null) {
                player.getInventory().addItem(getExplosiveItems());

                player.sendMessage("§eVocê recebeu itens explosivos por matar um jogador!");
            }
        }
    }
}
