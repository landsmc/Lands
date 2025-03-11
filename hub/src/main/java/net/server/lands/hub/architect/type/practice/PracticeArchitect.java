package net.server.lands.hub.architect.type.practice;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.menu.arcade.edit.ArcadeEditSelectorMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.NormalStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.architect.type.practice.menu.PracticeModeMenu;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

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

        NormalStats simulator = member.mergeStats(ArcadeType.PRACTICE_SIMULATOR_1V1, ArcadeType.PRACTICE_SIMULATOR_2V2);

        sidebar.addRow("sim_title", "§eSimulator:");
        sidebar.addRow("sim_wins", " §fWins: §7" + Util.formatNumber(simulator.getInt(ArcadeNormalStat.WINS)));
        sidebar.addRow("sim_winstreak", " §fWinstreak: §7" + Util.formatNumber(simulator.getInt(ArcadeNormalStat.WIN_STREAK)));

        sidebar.blankRow();

        sidebar.addRow("coins", "Coins: §6" + Util.formatNumber(member.getCoins()));
        sidebar.blankRow();

        sidebar.addRow("id", "Sala: §7#" + Engine.getServerId());
        sidebar.addRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(profile);
    }

    @Override
    public void handleHotbar(Player player) {
        super.handleHotbar(player);

        PlayerInventory inv = player.getInventory();

        inv.setItem(0, Item.of(Material.COMPASS, "§aSelecionar modo")
                .interact(event -> new PracticeModeMenu(event.getPlayer()).build()));

        inv.setItem(3, Item.of(Material.BLAZE_ROD, "§aDesafiar jogador"));
        inv.setItem(5, Item.of(Material.ANVIL, "§aEditar inventário")
                .interact(event -> new ArcadeEditSelectorMenu(event.getPlayer(), getServer()).build()));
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

    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(1.2).setY(0.5);
    }
}
