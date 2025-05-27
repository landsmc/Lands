package br.lands.dev.arcade.game.list.fps;

import br.lands.dev.arcade.game.Arcade;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.arcade.user.provider.types.FpsUser;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerDamageEvent;
import br.lands.dev.engine.event.IgnoreEvent;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.member.type.pvp.PvPMember;
import br.lands.dev.engine.member.type.pvp.objects.stats.asset.DefaultStatsAssets;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import static br.lands.dev.engine.util.Util.formatNumber;

@IgnoreEvent
public class FPS extends Arcade {

    public FPS(String mapSource, Integer minRooms, Integer maxRooms) {
        super(ArcadeType.PVP_FPS, mapSource, minRooms, maxRooms);
    }

    @EventHandler
    public void onCancelProtection(PlayerDamageEvent event) {
        Player player = event.getPlayer();

        if (isValid(player)) {
            User user = (User) User.of(player.getUniqueId());

            if (user.isProtected() && event.getCause().equals(EntityDamageEvent.DamageCause.FALL)) {
                event.setCancelled(true);

                user.setProtected(false);

                buildHotbar(player);

                player.sendMessage("§cVocê perdeu a sua proteção do spawn.");
            }
        }
    }

    @Override
    public void buildHotbar(Player player) {
        super.buildHotbar(player);

        PlayerInventory menu = player.getInventory();

        User user = (User) User.of(player.getUniqueId());

        if (user.isProtected())
            menu.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§cVoltar")
                    .interact(event -> new ProfileCommandProcessMessage(event.getPlayer().getUniqueId(), "lobby", ProfileCommandProcessMessage.CommandServerType.PROXY).submit()));
        else {

            BukkitUtil.sendRecraft(player);
            BukkitUtil.sendArmor(player, BukkitUtil.ArmorType.IRON);

            menu.setItem(0, Item.of(Material.DIAMOND_SWORD)
                    .enchantment(Enchantment.DAMAGE_ALL, 1)
                    .unbreakable());
        }
    }

    @Override
    public void handleSidebar(User userObj) {
        FpsUser user = (FpsUser) userObj;

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle("FPS");

        sidebar.addRow("date", "§8" + user.getArena().id());
        sidebar.blankRow();

        sidebar.addRow("kills", "Kills: §7" + formatNumber(user.getInt(DefaultStatsAssets.KILLS)));
        sidebar.addRow("deaths", "Deaths: §7" + formatNumber(user.getInt(DefaultStatsAssets.DEATHS)));
        sidebar.blankRow();

        sidebar.addRow("streak", "Killstreak: §a" + formatNumber(user.getInt(DefaultStatsAssets.KILLSTREAK)));

        sidebar.blankRow();
        sidebar.addRow("coins", "Coins: §6" + formatNumber(user.getMember().getCoins()));

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getAccount());
    }

    @Override
    public void loadEntities(Arena arena) {
        buildNpcHub(arena);
    }

    @Override
    public void handleDeath(User userObj, User killerObj) {
        FpsUser user = (FpsUser) userObj,
                killer = (FpsUser) killerObj;

        Account account = user.getAccount();

        PvPMember member = user.getMember();

        Arena arena = user.getArena();

        Player player = account.player();

        boolean hasKiller = killer != null;

        int xp = Engine.getRandom().ints(7, 15).findFirst().orElse(6);

        int killStreak = user.getInt(DefaultStatsAssets.KILLSTREAK);

        if (killStreak >= 5 && hasKiller) {
            arena.send(account.getColoredName() + "§e perdeu seu streak de §6" + killStreak + "§e para " + killer.getAccount().getColoredName() + "§e!");

            player.getWorld().strikeLightningEffect(player.getLocation());
        }

        user.addInt(DefaultStatsAssets.DEATHS, 1);
        user.getStats().setInt(DefaultStatsAssets.KILLSTREAK.id(), 0);

        member.updateStats(user.getStats());

        account.send("§cVocê morreu" + (hasKiller ? " para " + killer.getAccount().getNickname() : "") + ".",
                "§4-" + xp + " XP.");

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
            account = killer.getAccount();
            member = killer.getMember();

            xp = Engine.getRandom().ints(15, 30).findFirst().orElse(10);

            int coins = Engine.getRandom().ints(40, 100).findFirst().orElse(40);

            killer.addInt(DefaultStatsAssets.KILLS, 1);
            killer.addInt(DefaultStatsAssets.KILLSTREAK, 1);

            killStreak = killer.getInt(DefaultStatsAssets.KILLSTREAK);

            if (killStreak % 5 == 0)
                arena.send(account.getColoredName() + "§e alcançou um streak de §6" + killStreak + "§e!");

            member.addCoins(coins);

            member.updateStats(killer.getStats());

            account.send("§aVocê abateu " + player.getName() + ".",
                    "§b+" + xp + " XP",
                    "§6+" + coins + " Coins");

            BukkitUtil.sendArmor(account.player(), BukkitUtil.ArmorType.IRON);

            killer.setCombat(null);

            handleSidebar(killer);
        }
    }
}
