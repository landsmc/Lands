package net.server.lands.hub.architect.type.practice;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.menu.arcade.type.practice.PracticeMenu;
import net.server.lands.engine.bukkit.menu.profile.ProfileMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.architect.type.practice.menu.PracticeModeMenu;
import net.server.lands.hub.menu.collectible.CollectibleMenu;
import net.server.lands.hub.menu.navigation.mode.ModeSelectorMenu;
import net.server.lands.hub.menu.navigation.room.RoomSelectorMenu;
import net.server.lands.hub.user.User;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.util.List;

public class PracticeArchitect extends Architect {

    public PracticeArchitect() {
        super(ServerType.HUB_PRACTICE);
    }

    @Override
    public void join(Player player) {
        PracticeMember member = Engine.getPracticeData().of(player.getUniqueId());

        if (member == null)
            member = Engine.getPracticeData().save(new PracticeMember(player.getUniqueId()));

        Engine.getMemberController().save(member);

        super.join(player);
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
        sidebar.setTitle("§6§lPRACTICE");
        sidebar.blankRow();

        sidebar.addRow("lore_one", "§7Bem-vindo(a)!");
        sidebar.addRow("lore_two", "§7Clique na bussola!");
        sidebar.blankRow();

        List<ArcadeStats> morePlayed = member.getMorePlayedStats();

        for (ArcadeStats stats : morePlayed) {
            stats = member.getStatsWithMerge(stats.getArcade());

            ArcadeType arcade = stats.getArcade();

            String level = member.getLevelId(arcade);

            String id = arcade.getName().toLowerCase() + "_";

            sidebar.addRow(id + "_title", "§e" + arcade.getName() + ": " + level);
            sidebar.addRow(id + "_wins", sidebar.randomColor() + " §fWins: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WINS)));
            sidebar.addRow(id + "_winstreak", sidebar.randomColor() + " §fWinstreak: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)));
        }

        sidebar.blankRow();
        sidebar.addRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());

        sidebar.blankRow();
        sidebar.addWebsiteRow();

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
                .interact(event -> new PracticeModeMenu(event.getPlayer()).build()));

        inv.setItem(1, Item.of(Material.SKULL_ITEM, 3, "§aMeus dados")
                .skullByBase64(profile.getSkin().getValue())
                .interact(event -> new ProfileMenu(event.getPlayer()).build()));

        inv.setItem(2, Item.of(Material.EMERALD, "§aMenu do " + ServerType.PRACTICE.getName())
                .interact(event -> new PracticeMenu(event.getPlayer()).build()));

        inv.setItem(4, Item.of(Material.CHEST, "§aColecionáveis")
                .interact(event -> new CollectibleMenu(event.getPlayer()).build()));

        inv.setItem(5, Item.of(Material.BLAZE_ROD, "§aDesafiar jogador"));

        inv.setItem(7, Item.of(Material.INK_SACK, user.isVisiblePlayers() ? 10 : 8,
                "§fJogadores: " + (user.isVisiblePlayers() ? "§aVisíveis" : "§cInvisíveis")));

        inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§aSelecionar lobby")
                .interact(event -> new RoomSelectorMenu(event.getPlayer()).build()));

        player.updateInventory();
    }

    @Override
    public void chat(AsyncPlayerChatEvent event) {
        super.chat(event);

        Player player = event.getPlayer();
        String message = event.getMessage();

        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        Medal medal = profile.getMedal();

        Engine.getProfileController().listUnblocked(profile).forEach(target -> {
            TextComponent text = new TextComponent();

            TextComponent medalComponent = new TextComponent(!medal.isNone() ? medal.getColoredSymbol() + " " : "");

            if (!medal.isNone())
                medalComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(medal.getColoredName())));

            TextComponent tagComponent = new TextComponent(profile.getTag().getByPrefix(target.getTagPrefix()) + profile.getNickname() + ": ");

            text.addExtra(medalComponent);
            text.addExtra(tagComponent);

            text.addExtra(profile.isAllowColoredChat() ? "§f" + Util.color(message) : "§7" + message);

            target.send(text);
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
