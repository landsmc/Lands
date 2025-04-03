package net.server.lands.hub.architect.type.aquatic;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.service.menu.arcade.type.aquatic.AquaticMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.aquatic.AquaticMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.user.User;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;

public class Aquatic extends Architect {

    public Aquatic() {
        super(ServerType.HUB_AQUATIC);
    }

    @Override
    public void join(Player player) {
        UUID id = player.getUniqueId();

        AquaticMember member = Engine.getAquaticData().of(id, true);

        if (member == null)
            member = Engine.getAquaticData().save(new AquaticMember(id));

        Engine.getMemberController().save(member);

        super.join(player);
    }

    @Override
    public void quit(Player player) {
        super.quit(player);

        Engine.getAquaticData().startExpiration(player.getUniqueId());
        Engine.getMemberController().remove(player.getUniqueId(), AquaticMember.class);
    }

    @Override
    public void handleSidebar(User user) {
        Profile profile = user.getProfile();

        AquaticMember member = user.getMember(AquaticMember.class);

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle("§6§lWATER FIGHT");

        sidebar.addRow("id", "§7" + DateUtil.getCurrentDate() + " §8" + getId());
        sidebar.blankRow();

        sidebar.addRow("lore_one", "§7Bem-vindo(a)!");
        sidebar.addRow("lore_two", "§7Selecione um modo!");
        sidebar.blankRow();

        List<ArcadeStats> morePlayed = member.getMorePlayedStats();

        for (ArcadeStats stats : morePlayed) {
            stats = member.getStatsWithMerge(stats.getArcade());

            ArcadeType arcade = stats.getArcade();

            String id = arcade.getName().toLowerCase() + "_";

            sidebar.addRow(id + "_title", "§e" + arcade.getName() + ":");
            sidebar.addRow(id + "_wins", sidebar.randomColor() + " §fWins: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WINS)));
            sidebar.addRow(id + "_winstreak", sidebar.randomColor() + " §fWinstreak: §a" + Util.formatNumber(stats.getInt(ArcadeNormalStat.WIN_STREAK)));
        }

        sidebar.blankRow();
        sidebar.addRow("level", "Seu nível: " + member.getLevelId());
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

        inv.setItem(2, Item.of(Material.EMERALD, "§aMenu do " + ServerType.AQUATIC.getName())
                .interact(event -> new AquaticMenu(event.getPlayer()).build()));

        player.updateInventory();
    }

    @Override
    public void chat(Player player, String message) {
        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        AquaticMember member = user.getMember(AquaticMember.class);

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
        List<Location> list = getLocationsByKey("npc_stats", "npc_manoel", "npc_solo", "npc_duo");

        if (list.isEmpty()) return;

        handleStatsNpc(list.get(0));
        handleManoelNpc(list.get(1));

        handleArcadeNpc(ArcadeType.AQUATIC_SOLO, list.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTY1ODE4MTU1MjMyNywKICAicHJvZmlsZUlkIiA6ICI1MjhlYzVmMmEzZmM0MDA0YjYwY2IwOTA5Y2JiMjdjYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJQdWxpenppIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzQ4ODYxZDEzZjA0MzI2NDg0ZjZhMWFhZGVmMzQzYWJjYmNiM2ZkNzllZmU3NWYzZTQyYjFkNjI0NTc0MzllMGIiCiAgICB9CiAgfQp9",
                "YRlZSwQtXUVxtdFofPa8hnYT84u8HHjpTojbTV1cDjVEU5PwhwRSynK5CYO02RpIPK9oYQ6EaJ3fN9L6/753jeAeo1AofFfDbQmsR0pP8AioxEGNLEvpT9djvRaNvb0INYpZVOVqTcHS7EuhrUsKTKOukNSYG/WbhzoOrG89iAECC9/P37InFfNk2EpwJM0nbS7C2ngAsqDE9HKbmmFEMWGeVdfz5tmZ0qXDoIreE+pd95owSrITE+7FG839y0AH+STsZ/wdQ6mPKx56eaCwdXqHSUlkK4j6Z/xutgAowWkUwssnybiv71MgXkyoptBlhJZRf1iawMVyqHT+0Ienuhf5UZG0VEmWZx5s0zUcaeHjacEVCaj6kGt3tiW9JK3rK7bZlS8NxjM0r7Vxsp2kUnxgCyvwEBLS/ZJTRIgEcLioUjhVmWEU9CHUtW97un02WV7RQ+j1ByQlI2ngb+dmDhcVVHRsj7gVtgkXM9crL48AVwW5JpETz+JJ9G9SO1yywNYgKvzy8gZkDnoxKT6e7LQamb7YVOCwNWPxkLFV08Iibafed6MNolUEENq903mWabxeaCIM8NzhQU2VdpkHPA85BoMqW7CU7NA8cWqgCu7YrIkh05GTIFvqVNX42jDd8vkVydR1GH6+6g/1kRZt/EizOYk5ck1ZKQ1LiPNbsOg=");

        handleArcadeNpc(ArcadeType.AQUATIC_DUO, list.get(3),
                "eyJ0aW1lc3RhbXAiOjE1ODMwMTY5NzU2NjAsInByb2ZpbGVJZCI6IjUyOGUxZmNhZWZlNjQzMGRhMGNhNDBjNDczZWVhOGI4IiwicHJvZmlsZU5hbWUiOiJ3YXRlciIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjg3YWZhMDcxMmM0NjhiM2I2NWFlNzNmNjAzZjljM2RiMWMxMWVkYzc0MWY1MDkwODNlMGZjYmU3ZTNkYzg4ZiIsIm1ldGFkYXRhIjp7Im1vZGVsIjoic2xpbSJ9fX19",
                "Uva/noDdxRTb9pLQ5XRkBm0Qe+uz3FfVwOYS8zd9+NaYbRdT5eZxnfMkaZFJrppv7Adf3Y7/b7vmmn4hkeIudWn/Mdh8SvT3rlkopZDSnkxnsFS7btXKaqD4X/4PjloRaa2ppf4EyPa/jpHC6awxA8UCzgLyCOnNyq3KTqBcjpFZtzfrFn2FSzvCq7q5lAYlL3lBr/wQFUn2/QgoTRnPssussR2i/qa0uHMc0KePYH0D67wdYtZ3/ps3GFDyeUzzMAJfHBej4mXe01GbjDJIlaBTJKSwRKRdwFY5KBxunAdELds9FRMJXYxfcbOoPoXLwhfIXj1QrlXrJt1OAgZoJKj8aHZlKWk7n3/qpVK1fmbqlCZVuuJnCRKHI3tWQHX5Ygjr1xuH25bcuRnQhPc4ybsQFreqjtpxTxrozkWeXxIuvYLgaSEpxQ3hJcFPBcDW9/i/sxqNpO1dqOMgeHr6aOUCCNVWlU8x2yxLLmL6UCVckjmGANquGRIVAqIp5VX6I1cDsd6f4fxID+Rjj5ul18CaDvbUwGS2ItN3b9Xb+bmvDexS8DUbRXShjKGnK+uCpjzwTy5ADPDc+xA10pMFM9+Q0JeCVMuj1t/uZ6T5ricoGpfKoafYtpmlIHkFuTXsR6G0lYYrh/kLo0yeVf7wKZVKWs03mKYIbkAOrh84Thg=");
    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(1.8).setY(0.6);
    }
}
