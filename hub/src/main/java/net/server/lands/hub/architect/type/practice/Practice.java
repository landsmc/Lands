package net.server.lands.hub.architect.type.practice;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.level.LevelApi;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.event.list.update.type.UpdateType;
import net.server.lands.engine.bukkit.service.event.list.update.type.list.AsyncUpdateEvent;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.bukkit.menu.profile.ProfileMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.architect.type.practice.collectible.PracticeCollectible;
import net.server.lands.hub.architect.type.practice.leaderboard.LevelLeaderboard;
import net.server.lands.hub.architect.type.practice.menu.PracticeModeMenu;
import net.server.lands.hub.menu.collectible.CollectibleMenu;
import net.server.lands.hub.user.User;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Practice extends Architect {

    public Practice() {
        super(ServerType.HUB_PRACTICE);
    }

    @EventHandler
    public void onSendDuel(PlayerInteractAtEntityEvent event) {
        if (event.getRightClicked() instanceof Player) {
            Player player = event.getPlayer();

            User target = (User) User.of(event.getRightClicked().getUniqueId());

            if (target == null) return;

            ItemStack hand = player.getItemInHand();

            if (hand != null && hand.isType(Material.BLAZE_ROD))
                new PracticeModeMenu(player, target).build();
        }
    }

    @EventHandler
    public void onUpdateGame(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {

            for (UserModel user : User.getList()) {

                if (user == null) continue;

                Sidebar sidebar = user.getSidebar();

                if (sidebar != null)
                    sidebar.updateRow("in_game", "Em jogo: §e" + Engine.getServerData().getOnlinePlayers(ServerType.PRACTICE));
            }
        }
    }

    @Override
    public void join(Player player) {
        PracticeMember member = Engine.getPracticeData().of(player.getUniqueId());

        if (member == null)
            member = Engine.getPracticeData().save(new PracticeMember(player.getUniqueId()));

        Engine.getMemberController().save(member);

        handleLeaderboards(player);

        super.join(player);
    }

    protected void handleLeaderboards(Player player) {
        Location levelLeaderboardLocation = getLocation("leaderboard_level");

        if (levelLeaderboardLocation != null)
            CompletableFuture.runAsync(() -> new LevelLeaderboard(player, levelLeaderboardLocation).handle());

    }

    @Override
    public void quit(Player player) {
        super.quit(player);

        Engine.getPracticeData().startExpiration(player.getUniqueId());
        Engine.getMemberController().remove(player.getUniqueId(), PracticeMember.class);
    }

    @Override
    public void handleSidebar(User user) {
        Profile profile = user.getProfile();

        PracticeMember member = user.getMember(PracticeMember.class);

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle("§b§lPRACTICE");

        sidebar.addRow("base_1", "§0§7§m----------------");

        sidebar.addRow("rank", "Rank: " + profile.getGroup().getColoredName());
        sidebar.blankRow();

        sidebar.addRow("level", "Seu nível: " + LevelApi.getDefaultLevelColor(member.getInfoLevel()));
        sidebar.addRow("progress", "Progresso: §7" + Util.percentage(member.getInfoLevelXp(), member.getMinXpLevel()) + "%");

        sidebar.blankRow();
        sidebar.addRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());
        sidebar.addRow("in_game", "Em jogo: §e" + Engine.getServerData().getOnlinePlayers(ServerType.PRACTICE));

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.addRow("base_2", "§7§m----------------");

        sidebar.display();
        TagHandler.updateTag(profile);
    }

    @Override
    public void handleHotbar(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        PlayerInventory inv = player.getInventory();

        player.clearInventory();

        inv.setItem(0, Item.of(Material.COMPASS, "§aSelecionar modo")
                .interact(event -> new PracticeModeMenu(event.getPlayer(), null).build()));

        inv.setItem(1, Item.of(Material.SKULL_ITEM, 3, "§aMeus dados")
                .skullByBase64(profile.getSkin().getValue())
                .interact(event -> new ProfileMenu(event.getPlayer()).build()));

        inv.setItem(2, Item.of(Material.BLAZE_ROD, "§aDesafiar jogador"));

        inv.setItem(4, Item.of(Material.CHEST, "§aColecionáveis")
                .interact(event -> new CollectibleMenu(event.getPlayer()).build()));

        PracticeCollectible random = PracticeCollectible.random();

        inv.setItem(5, random.getItem());

        inv.setItem(7, Item.of(Material.INK_SACK, user.isVisiblePlayers() ? 10 : 8,
                "§fJogadores: " + (user.isVisiblePlayers() ? "§aVisíveis" : "§cInvisíveis")));

        inv.setItem(8, Item.of(Material.NAME_TAG, "§aCriar evento")
                .interact(event -> {}));

        player.updateInventory();
    }

    @Override
    public void chat(Player player, String message) {
        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        PracticeMember member = user.getMember(PracticeMember.class);

        Medal medal = profile.getMedal();

        Engine.getProfileController().listUnblocked(profile).forEach(target -> {
            String builder = (!medal.isNone() ? medal.getColoredSymbol() + " " : "")
                    + (!member.isLevelToShow(ArcadeType.NONE) ? member.getLevelId() + " " : "")
                    + profile.getTag().getByPrefix(target.getTagPrefix()) + profile.getNickname() + ": "
                    + (profile.isAllowColoredChat() ? "§f" + Util.color(message) : "§7" + message);

            target.send(builder);
        });
    }

    @Override
    public void handleEntities() {
        List<Location> list = getLocationsByKey("npc_stats");

        if (list.isEmpty()) return;

        handleStatsNpc(list.get(0));
    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(1.2).setY(0.5);
    }
}
