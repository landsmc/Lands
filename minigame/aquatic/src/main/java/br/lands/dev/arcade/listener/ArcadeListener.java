package br.lands.dev.arcade.listener;

import br.lands.dev.arcade.Aquatic;
import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.api.arcade.ArcadeHandler;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.map.rollback.RollbackBlock;
import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPreset;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.event.list.update.UpdateEvent;
import br.lands.dev.engine.bukkit.util.breaker.BlockBreakerApi;
import br.lands.dev.engine.bukkit.util.breaker.objects.BlockBreak;
import br.lands.dev.engine.bukkit.event.list.block.BlockBreakerReturnEvent;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerChatEvent;
import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;
import br.lands.dev.engine.bukkit.event.list.update.type.list.SyncUpdateEvent;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import br.lands.dev.engine.util.list.bukkit.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ArcadeListener implements Listener {

//    @EventHandler
//    public void onUpdate(UpdateEvent event) {
//        if (event.isType(UpdateType.SECOND)) {
//            for (ArcadeHandler handler : Aquatic.getManager().getArcade().getArcades()) {
//                if (handler instanceof Arcade arcade) {
//                    for (Room room : arcade.getArenas()) {
//                        Arena arena = (Arena) room;
//                        arcade.updateTeamStyleAll(arena);
//                    }
//                }
//            }
//        }
//    }

    @EventHandler
    public void onChat(PlayerChatEvent event) {
        Player player = event.getSender();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arena arena = user.getArena();

        Stream<User> stream = User.getList().stream()
                .filter(target -> arena.getPlayers().stream().anyMatch(targetPlayer -> targetPlayer.getUniqueId().equals(target.getPlayer().getUniqueId())))
                .map(target -> (User) target);

        if (!user.isVanish())
            stream = stream.filter(target -> target.isState(user.getState()));

        String stateTitle = user.isSpectator()
                ? "§7(ESPECTADOR) "
                : user.isState(PlayerState.DIED)
                ? "§7(MORTO) "
                : (user.getAccount().getMedal().isNone() ? "" : user.getAccount().getMedal().getColoredSymbol() + "§r ") + user.getMember().getLevelId() + " " + user.getTeam().getBrackets() + " ";

        stream.forEach(target -> {
            Player targetPlayer = target.getPlayer();

            if (targetPlayer != null)
                targetPlayer.sendMessage(
                        stateTitle + user.getAccount().getTag().getByPrefix(target.getAccount().getTagPrefix()) + player.getName() + ": §f" + event.getMessage()
                );
        });
    }

    @EventHandler
    public void onUpdater(SyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (ArcadeHandler handler : Aquatic.getManager().getArcade().getArcades()) {
                if (handler.getArenas().isEmpty()) continue;

                Arcade arcade = (Arcade) handler;

                List<Arena> arenas = new ArrayList<>(arcade.getArenas())
                        .stream().map(arena -> (Arena) arena)
                        .toList();

                arenas.forEach(Arena::handleTimer);
            }
        }

        /* Atualizando barras de Progresso */
        if (event.isType(UpdateType.TICK)) {
            BukkitEngine.getManager().getCooldown().getCooldownMap().forEach((id, list) -> {
                Player player = Bukkit.getPlayer(id);

                if (player == null) return;

                User user = (User) User.of(player.getUniqueId());

                if (user == null || !user.isPlayer() || !user.isPlayer()) return;

                // Atualizando barra de progressão
                Arcade arcade = user.getArcade();

                if (arcade.hasFlag(ArcadeFlag.LEVEL_BAR_XP))
                    list.stream().findFirst().ifPresent(cooldown -> BukkitUtil.updateLevelBar(player, cooldown.getEndTime(), (int) cooldown.getDuration()));
            });
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        // Bloquear interação com armadura
        if (event.getWhoClicked() instanceof Player player) {

            Inventory clicked = event.getClickedInventory();

            if (clicked == null) return;

            User user = (User) User.of(player.getUniqueId());

            if (user == null || !user.isPlayer()) return;

            Arena arena = user.getArena();

            if (arena.isState(RoomState.PLAYING) && !arena.getArcade().hasFlag(ArcadeFlag.CAN_MOVE_ARMOR)
                    && clicked.getType().equals(InventoryType.PLAYER) && event.getSlot() >= 36 && event.getSlot() <= 39)
                event.setCancelled(true);

        }
    }

    @EventHandler
    public void onBuild(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer()) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();
        Arcade arcade = arena.getArcade();

        if (!arena.isState(RoomState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (!arcade.hasFlag(ArcadeFlag.BUILD)) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();

        if (arcade.isNearSpawn(player, block.getLocation())) {
            event.setCancelled(true);
            return;
        }

        Location spawn = arena.getLocation("spawn"), blockLocation = block.getLocation();

        if (blockLocation.getBlockY() >= (spawn.getY() + arena.getMap().getBuildLimit())) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode construir no limite de altura.");
            return;
        }

        if (block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER || block.isLiquid()) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(false);

        // Ao colocar lã
        if (arcade.isAllowedToReceive(player) && block.getType() == Material.WOOL)
            BlockBreakerApi.handleBreakEffect(player.getUniqueId(), block, 3);

        arena.addRollBack(block, RollbackBlock.RollbackType.PLACE_BLOCK);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.hasMetadata("no_move")) {
            event.setCancelled(true);
            return;
        }

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer()) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();
        Arcade arcade = arena.getArcade();

        if (!arena.isState(RoomState.PLAYING) || !arcade.hasFlag(ArcadeFlag.BUILD)) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();

        if (!arena.isReversible(block)) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode quebrar este bloco.");
            return;
        }

        event.setCancelled(false);

        // Ao quebrar lãs
        if (arcade.isAllowedToReceive(player) && block.getType() == Material.WOOL) {
            TeamPreset team = user.getTeam();

            int blockId = block.getData(), teamId = ColorUtil.getIdByColor(team.getColor());

            BlockBreakerApi.remove(block.getLocation());

            block.setType(Material.AIR);

            // Se for a lã de outro time, não ir para o inventário
            if (blockId != teamId) return;

            int totalItems = BukkitUtil.getItemAmount(player, Material.WOOL);

            if (totalItems < 16)
                player.getInventory().addItem(Item.of(Material.WOOL, teamId));

            return;
        }

        arena.addRollBack(block, RollbackBlock.RollbackType.REMOVE_BLOCK);
    }

    @EventHandler
    public void onWoolReturn(BlockBreakerReturnEvent event) {
        BlockBreak blockBreak = event.getBlock();

        if (blockBreak.hasOwner()) {
            Player owner = blockBreak.getOwner();

            User user = (User) User.of(owner.getUniqueId());

            if (user != null && user.getArcade().isAllowedToReceive(owner)) {

                int blockId = blockBreak.getBlockId();

                owner.getInventory().addItem(Item.of(Material.WOOL, blockId));
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.hasMetadata("no_move") && (event.getTo().getX() != event.getFrom().getX() || event.getTo().getZ() != event.getFrom().getZ()))
            event.setTo(event.getFrom());
    }
}