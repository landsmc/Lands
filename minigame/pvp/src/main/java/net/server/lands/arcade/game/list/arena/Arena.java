package net.server.lands.arcade.game.list.arena;

import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.list.arena.objects.controller.KitController;
import net.server.lands.arcade.game.list.arena.objects.feast.Feast;
import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.arcade.game.list.arena.objects.kit.menu.DailyKitMenu;
import net.server.lands.arcade.game.list.arena.objects.kit.menu.ShopMenu;
import net.server.lands.arcade.user.User;
import net.server.lands.arcade.user.provider.types.ArenaUser;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.server.HologramServer;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.pvp.PvPMember;
import net.server.lands.engine.profile.member.type.pvp.objects.stats.asset.DefaultStatsAssets;
import net.server.lands.engine.profile.metadata.permission.Permission;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.TimeUtil;
import net.server.lands.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.util.Arrays;

import static net.server.lands.engine.util.Util.formatNumber;

@IgnoreEvent
public class Arena extends Arcade {

    private final String FEAST_PROPERTY = "arcade-feast",
            FEAST_HOLOGRAM_KEY = "arcade-feast-hologram";

    public static final String DAILY_KIT_COOLDOWN = "arcade-pvp-daily-kit";

    public Arena(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PVP_ARENA, mapSource, minRooms, maxRooms);
    }

    @Override
    public void join(User user) {
        super.join(user);

//            CompletableFuture.runAsync(() -> new ArenaKillsLeaderboard(user.getAccount().player(), user.getArena()).handle());
    }

    public Feast getFeast(net.server.lands.arcade.game.arena.Arena arena) {
        return (Feast) arena.getProperty(FEAST_PROPERTY);
    }

    public void updateFeast(net.server.lands.arcade.game.arena.Arena arena, Feast feast) {
        arena.writeProperty(FEAST_PROPERTY, feast);
    }

    public HologramServer getFeastHologram(net.server.lands.arcade.game.arena.Arena arena) {
        return (HologramServer) arena.getProperty(FEAST_HOLOGRAM_KEY);
    }

    @Override
    public void timer(net.server.lands.arcade.game.arena.Arena arena) {
        if (!arena.hasProperty(FEAST_PROPERTY)) {
            Feast feast = new Feast(arena, arena.getLocation("feast_spawn"));

            HologramServer feastHologram = BukkitEngine.getManager().getHologram().spawnServer(FEAST_HOLOGRAM_KEY, feast.getLocation().clone().add(0, 1, 0));

            feastHologram.setText(Arrays.asList(
                    "§6§lFEAST",
                    "§eSurgirá em §b" + TimeUtil.formatTime(feast.getTime())
            ));

            arena.writeProperty(FEAST_PROPERTY, feast);
            arena.writeProperty(FEAST_HOLOGRAM_KEY, feastHologram);
        } else {

            Feast feast = getFeast(arena);

            if (feast.getTime() > 0)
                feast.setTime(feast.getTime() - 1);

            int time = feast.getTime();

            /* Atualizar Holograma */
            HologramServer hologram = getFeastHologram(arena);

            if (hologram != null) {
                String remainingTime = TimeUtil.formatTime(feast.getTime());

                hologram.setText(1, (!feast.isSpawned() ? "§eSurgirá em" : "§eSerá removido em") + " §b" + remainingTime);
            }

            /* Executar operações do feast */
            if (time > 0 && time <= 60 && (time % 15 == 0 || time <= 5)) {
                arena.send("§cO feast será " + (feast.isSpawned() ? "removido" : "spawnado") + " em " + TimeUtil.formatTime(time, TimeUtil.TimeFormat.NORMAL) + ".");
            }

            if (time <= 0) {
                if (feast.isSpawned())
                    feast.destruct();
                else
                    feast.spawn();
            }

            arena.writeProperty(FEAST_PROPERTY, feast);
        }
    }

    @Override
    public void loadEntities(net.server.lands.arcade.game.arena.Arena arena) {
        buildNpcHub(arena);
    }

    @Override
    public void handleDeath(User userObj, User killerObj) {
        ArenaUser user = (ArenaUser) userObj,
                killer = (ArenaUser) killerObj;

        Profile account = user.getProfile();

        PvPMember member = user.getMember();

        net.server.lands.arcade.game.arena.Arena arena = user.getArena();

        Player player = account.player();

        boolean hasKiller = killer != null;

        int xp = Engine.getRandom().ints(7, 15).findFirst().orElse(6);

        int killstreak = user.getInt(DefaultStatsAssets.KILLSTREAK);

        if (killstreak >= 5 && hasKiller) {
            arena.send(account.getColoredName() + "§e perdeu seu streak de §6" + killstreak + "§e para " + killer.getProfile().getColoredName() + "§e!");

            player.getWorld().strikeLightningEffect(player.getLocation());
        }

        user.getStats().setInt(DefaultStatsAssets.KILLSTREAK.id(), 0);

        account.send("§cVocê morreu" + (hasKiller ? " para " + killer.getProfile().getNickname() : "") + ".",
                "§4-" + xp + " XP.");

        member.updateStats(user.getStats());

        if (player.getFireTicks() > 0)
            Engine.getExecutor().runTask(() -> player.setFireTicks(0), 5L);

        /* Drop Itens do Inventário */
        for (ItemStack content : player.getInventory().getContents()) {
            if (content != null && BukkitUtil.isRecraft(content.getType()))
                player.getWorld().dropItemNaturally(player.getLocation(), content);
        }

        user.setCombat(null);
        user.getArena().spawn(player);

        if (hasKiller) {
            account = killer.getProfile();
            member = killer.getMember();

            xp = Engine.getRandom().ints(15, 30).findFirst().orElse(10);

            int coins = Engine.getRandom().ints(40, 100).findFirst().orElse(40);

            killer.addInt(DefaultStatsAssets.KILLS, 1);
            killer.addInt(DefaultStatsAssets.KILLSTREAK, 1);

            if (killer.getInt(DefaultStatsAssets.KILLSTREAK) % 5 == 0)
                arena.send(account.getColoredName() + "§e alcançou um streak de §6" + killer.getInt(DefaultStatsAssets.KILLSTREAK) + "§e!");

            member.addCoins(coins);

            member.updateStats(killer.getStats());

            account.send("§aVocê abateu " + player.getName() + ".",
                    "§b+" + xp + " XP",
                    "§6+" + coins + " Coins");

            killer.setCombat(null);

            handleSidebar(killer);
        }
    }

    @Override
    public void handleSidebar(User userObj) {
        ArenaUser user = (ArenaUser) userObj;

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle("ARENA");

        sidebar.addRow("date", "§7" + DateUtil.getCurrentDate() + " §8" + user.getArena().id());
        sidebar.blankRow();

        sidebar.addRow("kills", "Kills: §7" + formatNumber(user.getInt(DefaultStatsAssets.KILLS)));
        sidebar.addRow("deaths", "Deaths: §7" + formatNumber(user.getInt(DefaultStatsAssets.KILLS)));
        sidebar.blankRow();

        if (user.hasPrimary() && !user.getPrimary().isEmpty())
            sidebar.addRow("primary", "Kit 1: §a" + user.getPrimary().getName());

        if (user.hasSecondary() && !user.getSecondary().isEmpty())
            sidebar.addRow("secondary", "Kit 2: §a" + user.getSecondary().getName());

        sidebar.addRow("streak", "Killstreak: §a" + formatNumber(user.getInt(DefaultStatsAssets.KILLSTREAK)));

        sidebar.blankRow();
        sidebar.addRow("coins", "Coins: §6" + formatNumber(user.getMember().getCoins()));

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getProfile());
    }

    @Override
    public void buildHotbar(Player player) {
        super.buildHotbar(player);

        ArenaUser user = (ArenaUser) ArenaUser.of(player.getUniqueId());

        PlayerInventory menu = player.getInventory();

        if (user.isProtected()) {
            for (int i = 0; i < 2; i++) {
                int id = i + 1;

                menu.setItem(i, Item.of(Material.CHEST, "§aSelecionar Kit " + id)
                        .interact(event -> event.getPlayer().performCommand("kit" + (id > 1 ? "2" : ""))));
            }

            menu.setItem(4, Item.of(Material.STORAGE_MINECART, "§aKit Diário")
                    .flags(ItemFlag.values())
                    .enchantment(Enchantment.DURABILITY, 1)
                    .interact(event -> {
                        Player target = event.getPlayer();

                        Profile account = Engine.getProfileController().of(target.getUniqueId());

                        if (account.hasCooldown(DAILY_KIT_COOLDOWN)) {
                            Permission permission = account.getPermissions().stream()
                                    .filter(searched -> searched.getKey().toLowerCase().startsWith("arcade.pvp.kit") && searched.isTemporary())
                                    .findFirst()
                                    .orElse(null);

                            if (permission != null) {
                                String[] parts = permission.getKey().split("\\.");

                                String keyName = parts[parts.length - 1];
                                String kitName = keyName.substring(0, 1).toUpperCase() + keyName.substring(1).toLowerCase();

                                account.send("§aO seu kit diário é o " + kitName + ".");
                                account.sound(Sound.NOTE_BASS);
                            } else
                                account.send("§cAguarde " + account.getCooldownTime(DAILY_KIT_COOLDOWN) + " para resgatar outro kit.");

                            return;
                        }

                        if (KitController.getKitsUserDontHave(target).isEmpty()) {
                            account.send("§cVocê já possui todos os kits!");
                            return;
                        }

                        new DailyKitMenu(target).build();
                    }));

            menu.setItem(5, Item.of(Material.EMERALD, "§aLoja de Kits")
                    .interact(event -> new ShopMenu(event.getPlayer()).build()));

            menu.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar")
                    .interact(event -> new ProfileCommandProcessMessage(event.getPlayer().getUniqueId(), "lobby", ProfileCommandProcessMessage.CommandServerType.PROXY).submit()));
        } else {

            BukkitUtil.sendRecraft(player, 20);

            int slot = 1;

            if (user.hasPrimary()) {
                Kit primary = user.getPrimary();

                for (ItemStack item : primary.getSpecialItems()) {
                    menu.setItem(slot, item);
                    slot++;
                }
            }

            if (user.hasSecondary()) {
                Kit secondary = user.getSecondary();

                for (ItemStack item : secondary.getSpecialItems()) {
                    menu.setItem(slot, item);
                    slot++;
                }
            }

            Item sword = Item.of(Material.STONE_SWORD, "§eEspada").unbreakable();

            if (user.isNotUsingKit())
                sword.name("§cEspada Afiada")
                        .enchantment(Enchantment.DAMAGE_ALL, 1);

            menu.setItem(0, sword);
            menu.setItem(8, Item.of(Material.COMPASS, "§aBússola"));
        }
    }

    @EventHandler
    public void onCancelProtection(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (isValid(player)) {
            User user = (User) User.of(player.getUniqueId());

            net.server.lands.arcade.game.arena.Arena arena = user.getArena();

            Location spawn = arena.getLocation("spawn");

            Location playerLocation = player.getLocation();

            if (user.isProtected() && playerLocation.getY() <= (spawn.getY() - 10) && event.getCause().equals(EntityDamageEvent.DamageCause.FALL)) {
                event.setCancelled(true);

                user.setProtected(false);

                buildHotbar(player);

                player.sendMessage("§cVocê perdeu a sua proteção do spawn.");
            }
        }
    }

    @EventHandler
    public void onJumper(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (isValid(player)) {
            Block down = event.getTo().getBlock().getRelative(BlockFace.DOWN);

            Vector velocity = player.getLocation().getDirection();

            /* Bloco de Slime */
            if (down.getType().equals(Material.SLIME_BLOCK))
                handleLauncher(player, velocity.multiply(4).setY(1.5));

            if (down.getType().equals(Material.SPONGE))
                handleLauncher(player, velocity.setY(7));
        }
    }

    @EventHandler
    public void fallByLauncher(PlayerDamageEvent event) {
        User user = (User) User.of(event.getPlayer().getUniqueId());

        if (user != null && user.isLauncher() && event.getCause().equals(EntityDamageEvent.DamageCause.FALL)) {
            event.setCancelled(true);

            user.setLauncher(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onCompass(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (isValid(player)) {
            if (event.hasItem() && event.getAction().name().contains("RIGHT")) {
                ItemStack item = event.getItem();

                if (item.isType(Material.COMPASS)) {
                    boolean searched = false;

                    for (Entity entity : player.getNearbyEntities(150, 200, 150)) {
                        if (!(entity instanceof Player) || !isValid((Player) entity)) break;

                        User target = (User) User.of(entity.getUniqueId());

                        if (!target.isProtected()) {
                            player.setCompassTarget(entity.getLocation());
                            player.sendMessage("§aBussola apontando para " + entity.getName() + ".");

                            searched = true;
                            break;
                        }
                    }

                    if (!searched)
                        player.sendMessage("§cNenhum jogador foi encontrado.");

                    return;
                }
            }

            if (event.hasBlock()) {
                Block clicked = event.getClickedBlock();

                if (clicked.hasMetadata("feast"))
                    event.setCancelled(false);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPrepareEnchant(PrepareItemEnchantEvent event) {
        Player enchanter = event.getEnchanter();

        if (isValid(enchanter) && event.getInventory() instanceof EnchantingInventory) {
            EnchantingInventory inventory = (EnchantingInventory) event.getInventory();

            int[] expLevelCosts = event.getExpLevelCostsOffered();

            Arrays.fill(expLevelCosts, 1);
        }
    }

    @EventHandler
    public void enchantOpen(InventoryOpenEvent event) {
        if (event.getPlayer() instanceof Player && event.getInventory() instanceof EnchantingInventory) {
            Player player = (Player) event.getPlayer();

            EnchantingInventory inventory = (EnchantingInventory) event.getInventory();

            if (isValid(player))
                inventory.setItem(1, new Item(Material.INK_SACK, 3, 4));
        }
    }

    @EventHandler
    public void enchantClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player && event.getInventory() instanceof EnchantingInventory) {
            Player player = (Player) event.getWhoClicked();

            if (isValid(player) && event.getSlot() == 1)
                event.setCancelled(true);
        }
    }

    @EventHandler
    public void enchantClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player && event.getInventory() instanceof EnchantingInventory) {
            Player player = (Player) event.getPlayer();

            EnchantingInventory inventory = (EnchantingInventory) event.getInventory();

            if (isValid(player))
                inventory.removeItem(new Item(Material.INK_SACK, 3, 4));
        }
    }

    @EventHandler
    public void onPlayerDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        if (isValid(player)) {
            ItemStack stack = event.getItemDrop().getItemStack();

            if (stack == null || stack.isType(Material.AIR)) return;

            ArenaUser user = (ArenaUser) ArenaUser.of(player.getUniqueId());

            if (user == null || user.isProtected()) {
                event.setCancelled(true);
                return;
            }

            Kit primary = user.getPrimary(), secondary = user.getSecondary();

            if (primary != null && primary.withSpecial(stack) || secondary != null && secondary.withSpecial(stack))
                event.setCancelled(true);
        }
    }
}
