package net.server.lands.arcade.listener;

import net.server.lands.arcade.event.PlayerBedBreakEvent;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.arena.context.objects.top.enums.TopType;
import net.server.lands.arcade.structure.generator.objects.type.forge.ForgeGenerator;
import net.server.lands.arcade.structure.generator.objects.type.ore.OreGenerator;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.rollback.RollbackBlock;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.event.list.update.type.list.SyncUpdateEvent;
import net.server.lands.engine.bukkit.service.manager.Manager;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedOre;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.item.BedWarsItem;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.BedDestroyCollectible;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.bed.list.Random;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.type.BedCollectibleType;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.github.paperspigot.Title;

import java.util.Arrays;
import java.util.List;

public class ArcadeListener implements Listener {

    private final Manager manager = BukkitEngine.getManager();

    private final List<Material> ALLOWED_DROP_ITEMS = Arrays.asList(
            Material.BOW, Material.ARROW, Material.GOLDEN_APPLE, Material.ENDER_PEARL,
            Material.EGG, Material.FIREBALL, Material.MAGMA_CREAM, Material.STICK
    );

    private final List<String> BLOCKED_CHEST_ITEMS = Arrays.asList(
            "SHEARS", "_AXE", "_PICKAXE", "WOOD_SWORD"
    );

    @EventHandler
    public void onSyncUpdate(SyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {
            for (ArcadeHandler holder : manager.getArcade().getArcades()) {
                if (!(holder instanceof Arcade arcade)) continue;

                List<Arena> arenaList = arcade.getArenas().stream().map(room -> (Arena) room).toList();

                arenaList.forEach(Arena::handleTimer);
            }
        }
    }

    @EventHandler
    public void onChestInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        Arena arena = user.getArena();

        Team team = user.getTeam();

        Block clicked = event.getClickedBlock();

        if (event.hasBlock()) {

            if (!user.isPlayer() || !user.isState(PlayerState.PLAYING)) {
                event.setCancelled(true);
                return;
            }

            if (clicked.getType().equals(Material.CHEST) && !team.inIsland(clicked.getLocation())) {
                Team chestTeam = arena.getTeamList()
                        .stream()
                        .filter(search -> search.inIsland(clicked.getLocation()))
                        .findFirst().orElse(null);

                if (chestTeam != null && !chestTeam.isDead()) {
                    event.setCancelled(true);

                    player.sendMessage("§cVocê não pode abrir o baú de outro time enquanto ele está vivo.");
                }
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        ItemStack stack = event.getItemDrop().getItemStack();

        if (stack == null || (stack.isType(Material.AIR) || stack.isType(Material.WOOD_SWORD))) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();

        if (!arena.isState(RoomState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        if (stack.isOre() || stack.getType().isBlock()) {
            event.setCancelled(false);
            return;
        }

        /* Dropou espada de ferro, pedra, etc, volta a sword de madeira pro inventário */
        if (stack.getType().name().contains("_SWORD") && !stack.getType().equals(Material.WOOD_SWORD)) {
            event.setCancelled(false);

            if (!BukkitUtil.hasItemInInventory(player, Material.WOOD_SWORD))
                player.getInventory().addItem(new ItemStack(Material.WOOD_SWORD));

            return;
        }

        event.setCancelled(!ALLOWED_DROP_ITEMS.contains(stack.getType()));
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        ItemStack hand = player.getItemInHand();

        if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK)
            && event.hasBlock() && ServerOptions.NON_INTERACTIVE_BLOCKS.contains(event.getClickedBlock().getType())) {

            if (!player.isSneaking() || hand == null || !hand.getType().isBlock())
                event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockChestItems(InventoryClickEvent event) {
        // Bloquear interação com armadura
        if (event.getClickedInventory() != null && event.getClickedInventory().getType().equals(InventoryType.PLAYER)
            && event.getSlot() >= 36 && event.getSlot() <= 39) {
            event.setCancelled(true);
            return;
        }

        // Bloquear interações com itens específicos no baú
        Inventory top = event.getView().getTopInventory();

        if (top.getSize() == 27 && top.getType().name().contains("CHEST")) {
            ItemStack item = event.getAction().equals(InventoryAction.HOTBAR_SWAP)
                    ? event.getWhoClicked().getInventory().getItem(event.getHotbarButton())
                    : event.getCurrentItem();

            if (item != null && (BLOCKED_CHEST_ITEMS.stream().anyMatch(name -> item.getType().name().contains(name))
                                 || item.isSimilar(BedWarsItem.UTIL_TRACKING.getStack())))
                event.setCancelled(true);
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Arena arena = user.getArena();

        Arena.ChatType type = arena.isSlot(Slot.SOLO) || !arena.isState(RoomState.PLAYING) || !user.isPlayer()
                ? Arena.ChatType.GLOBAL
                : Arena.ChatType.TEAM;

        arena.chat(type, user, event.getMessage());
    }

    @EventHandler
    public void onSeeds(ItemSpawnEvent event) {
        ItemStack stack = event.getEntity().getItemStack();

        if (stack != null && stack.isType(Material.SEEDS))
            event.setCancelled(true);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();

        Block block = event.getBlockPlaced();

        if (arena.isProtectedArea(block.getLocation())) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode colocar blocos aqui.");
            return;
        }

        event.setCancelled(!arena.isState(RoomState.PLAYING));

        if (!arena.isReversible(block))
            arena.addRollBack(block, RollbackBlock.RollbackType.PLACE_BLOCK);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.isState(PlayerState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();

        if (!arena.isState(RoomState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        Team team = user.getTeam();

        Block block = event.getBlock();

        boolean isBed = block.getType().name().contains("BED");

        if (isBed && team.isYourBed(block.getLocation())) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode quebrar a sua cama.");
            return;
        }

        if (block.getType().name().contains("GRASS") && !block.getType().equals(Material.GRASS)) {
            event.setCancelled(true);

            block.setType(Material.AIR);
            return;
        }

        if (!arena.isReversible(block) && !isBed) {
            event.setCancelled(true);

            player.sendMessage("§cVocê não pode quebrar este bloco.");
            return;
        }

        if (!event.isCancelled()) {

            if (isBed) {
                Team bedTeam = arena.getTeam(block.getLocation());

                if (bedTeam != null)
                    new PlayerBedBreakEvent(player, arena, team, bedTeam, block.getLocation()).call();
                else {
                    event.setCancelled(true);

                    player.sendMessage("§cNão foi possível quebrar a cama. Contate um administrador!");
                }
            }
        }
    }

    private final List<String> bedBreakMessages = Arrays.asList(
            "foi completamente obliterada por", "foi destruída por", "foi transformada em cinzas por", "foi desmontada por"
    );

    @EventHandler
    public void onPlayerBedBreak(PlayerBedBreakEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        Arena arena = event.getArena();
        Team team = event.getTeam(), bedTeam = event.getBedTeam();

        String message = bedBreakMessages.get(Engine.getRandom().nextInt(bedBreakMessages.size()));

        BedMember member = user.getMember();

        user.setBedDestruction();

        int xp = 200;

        user.setXpGain(200);

        player.sendMessage("§b+" + xp + " XP §7(Cama Quebrada)");

        arena.getArcade().updateSidebar(user);

        arena.verifyTop(TopType.BED_DESTRUCTION, player.getUniqueId(), user.getBedDestruction());

        arena.send("",
                "§f§lCAMA DESTRUÍDA §f» §7A " + bedTeam.getColor() + "Cama do " + bedTeam.getName()
                + "§7 " + message + " " + team.getColor() + player.getName() + "§7.",
                "");

        // Renderizar animação

        BedDestroyCollectible destroy = (BedDestroyCollectible) member.getActiveCollectible(BedCollectibleType.BED_DESTRUCTION);

        if (destroy != null) {
            if (!destroy.isNotEqual(Random.class)) {
                destroy = (BedDestroyCollectible) member.getRandomCollectible(BedCollectibleType.BED_DESTRUCTION);

                if (destroy == null)
                    destroy = (BedDestroyCollectible) member.getCollectible(BedCollectibleType.BED_DESTRUCTION, "Nenhuma");
            }

            destroy.execute(event.getLocation());
        }

        Engine.getExecutor().runTask(() -> arena.getUsers().forEach(arena::updateSidebarTeams), 2L);

        bedTeam.destructBed();

        bedTeam.getPlayers().forEach(target -> target.sendTitle(new Title(
                bedTeam.getColor() + "§lCAMA DESTRUÍDA",
                "§7Você não vai mais renascer!",
                0, 40, 90)));

        arena.sound(Sound.ENDERDRAGON_GROWL, 13, 1);
    }

    @EventHandler
    public void onPlayerPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();

        User user = (User) User.of(player.getUniqueId());

        if (user == null || !user.isPlayer() || !user.getArena().isState(RoomState.PLAYING)) {
            event.setCancelled(true);
            return;
        }

        Arena arena = user.getArena();

        Team team = user.getTeam();

        Item item = event.getItem();

        ItemStack stack = item.getItemStack();

        // Item é um minério
        if (stack.isOre()) {
            ItemMeta meta = stack.getItemMeta();

            if (meta != null && meta.hasDisplayName()) {
                String displayName = meta.getDisplayName();

                String[] parts = displayName.split("-");

                if (parts.length >= 3) {
                    String id = parts[2];

                    ForgeGenerator forge = team.getForge(id);

                    if (forge != null) {
                        int drops = forge.getDrops() - 1;

                        if (drops < 0)
                            drops = 0;

                        forge.setDrops(drops);
                    } else {
                        OreGenerator generator = arena.getGenerator(id);
                        if (generator != null) {
                            int drops = generator.getDrops() - 1;

                            if (drops < 0)
                                drops = 0;

                            generator.setDrops(drops);
                        }
                    }
                }

                meta.setDisplayName(null); // limpa o displayName depois
                stack.setItemMeta(meta);
            }

            return;
        }

        if (stack.isSword()) {

            boolean hasWoodSword = BukkitUtil.hasItemInInventory(player, Material.WOOD_SWORD);

            // Não é uma espada de madeira
            if (!stack.isType(Material.WOOD_SWORD)) {
                if (hasWoodSword)
                    player.getInventory().remove(Material.WOOD_SWORD);
            } else {

                // Se ele já tiver uma espada de madeira, remover essa que ele pegou
                if (hasWoodSword)
                    stack.setType(Material.AIR);
            }

            player.updateInventory();

            return;
        }

        if (stack.isType(Material.WOOL) || stack.isType(Material.STAINED_CLAY)) {
            int hexColor = ColorUtil.getIdByColor(team.getColor());

            if (stack.getDurability() != hexColor)
                stack.setDurability((short) hexColor);
        }
    }
}
