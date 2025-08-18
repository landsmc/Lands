package br.lands.dev.hub.architect.type.bedwars;

import br.lands.dev.engine.bukkit.api.npc.list.client.NpcClient;
import br.lands.dev.hub.architect.type.bedwars.leaderboard.BedFinalKillLeaderboard;
import br.lands.dev.hub.architect.type.bedwars.leaderboard.BedLevelLeaderboard;
import br.lands.dev.hub.architect.type.bedwars.leaderboard.BedRankLeaderboard;
import br.lands.dev.hub.architect.type.bedwars.leaderboard.BedWinsLeaderboard;
import br.lands.dev.hub.host.Host;
import com.mojang.authlib.properties.Property;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.map.location.SignedLocation;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.client.HologramClient;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.api.npc.list.server.NpcServer;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.BedWarsMenu;
import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;
import br.lands.dev.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.member.objects.elo.Elo;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.BedCollectibleController;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.profile.ProfileType;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.StringUtil;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.hub.architect.type.bedwars.menu.BedRankedMenu;
import br.lands.dev.hub.architect.type.bedwars.menu.BedNormalNavigationMenu;
import br.lands.dev.hub.architect.type.bedwars.menu.BedVersusMenu;
import br.lands.dev.hub.user.User;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class BedWars extends Architect {

    public BedWars() {
        super(ServerType.HUB_BEDWARS);
    }

    @Override
    public void load() {
        super.load();

        BedCollectibleController.handle(Hub.getInstance());
    }

    @Override
    public void unload() {
        BedCollectibleController.disable();
    }

    @Override
    public void join(Player player) {
        UUID id = player.getUniqueId();

        BedMember member = Engine.getBedData().of(id, true);

        if (member == null)
            member = Engine.getBedData().save(new BedMember(id));

        Engine.getMemberController().save(member);
        Engine.getBedData().cancelExpiration(id);

        User user = (User) User.of(player.getUniqueId());

        // Renderizar tabelas de classificações
        super.join(player);

        CompletableFuture.runAsync(() -> handleLeaderboards(user));
    }

    @Override
    public void quit(Player player) {
        super.quit(player);

        Engine.getBedData().startExpiration(player.getUniqueId());
    }

    @Override
    public void handleSidebar(User user) {
        BedMember member = user.getMember(BedMember.class);

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle("BED WARS");

        sidebar.blankRow();

        int xp = member.isProfile(ProfileType.NORMAL)
                ? member.getInfoLevelXp()
                : member.getEloXp(),
                minXp = member.isProfile(ProfileType.NORMAL)
                        ? member.getMinXpLevel()
                        : member.getNextElo() != null ? member.getNextElo().getMinXp() : member.getElo().getMinXp();

        sidebar.addRow("rank", member.isProfile(ProfileType.RANKED) ? "Rank: " + member.getElo().getFullName()
                : "Nível: " + member.getLevelId());
        sidebar.blankRow();

        sidebar.addRow("progress", "Progresso: §b" + Util.formatNumberWithLetter(xp) + "§7/§a" + Util.formatNumberWithLetter(minXp));
        sidebar.addRow("progress_bar", " §8[" + Util.createProgressBar(
                ChatColor.GREEN, ChatColor.GRAY, Constant.SQUARE_SYMBOL, xp, minXp, 10, false) + "§8]");

        sidebar.blankRow();

        sidebar.addRow("wins", "Wins: §a" + Util.formatNumber(member.getTotalWins()));
        sidebar.addRow("winstreak", "Winstreak: §a" + Util.formatNumber(member.getTotalWinstreak()));
        sidebar.blankRow();

        sidebar.addRow("final_kills", "Kills Finais: §a" + Util.formatNumber(member.getTotalFinalKills()));
        sidebar.addRow("bed_kill", "Camas Quebradas: §a" + Util.formatNumber(member.getTotalBedDestruction()));

        sidebar.blankRow();
        sidebar.addRow("players", "Jogadores: §a" + Util.formatNumber(Engine.getServerData().getOnlinePlayers()));

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(user.getAccount());
    }

    @Override
    public void handleHotbar(Player player) {
        super.handleHotbar(player);

        PlayerInventory inv = player.getInventory();

        inv.setItem(2, Item.of(Material.EMERALD, "§aMenu do " + ServerType.BEDWARS.getName())
                .interact(event -> new BedWarsMenu(event.getPlayer()).build()));
    }

    @Override
    public void handleEntities(User user) {
        List<Location> list = getLocationsByKey(
                user.getHost().getWorld(), "npc_stats", "npc_manoel", "npc_solo", "npc_duo",
                "npc_trio", "npc_quartet", "npc_competitive", "npc_versus", "npc_explosive");

        for (SignedLocation signed : getLocationsByName("emerald")) {
            Location emerald = signed.synthetic().of(user.getHost().getWorld());

            if (emerald != null)
                buildHeadRotation(user.getPlayer(), emerald);
        }

        handleStatsNpc(user.getPlayer(), list.get(0));

        handleManoelNpc(user.getPlayer(), list.get(1));

        handleArcadeNpc(user.getPlayer(), ArcadeType.BEDWARS_SOLO, list.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NTk0OTQzMjA4MiwKICAicHJvZmlsZUlkIiA6ICJkZTE0MGFmM2NmMjM0ZmM0OTJiZTE3M2Y2NjA3MzViYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJTUlRlYW0iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjAyMmRhZjY5NjA3ODI3OWQ4Y2NkMTI3NGNjMGVkMWExMWIzNmFiYzRjYzdlOTAwMjFkMWFlZjE1NmQ1YjU5MSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
                "QANFkY1Toeq0WemWrnwrjTJrbjJE+/VT6HWjEomipIe4zycjjjPcYSrS4jY4lESBwRUhXwzKqlSdWWtSl1exRunAAUYCCm6fDF+2p85aicYvAcy14lvkna+oMoJScjNsFOyEXX3qxaBRxaUYgjZaH0ULh4qofPhBnJcA2LsV46lMHoz+5E7J2gKoOoP4pxCDJC02WJFaeNN2EFJ6CsUKYJRhENSJaLoRvEzJQLl926iq+r5R0gAQ5mNpmXdZOhjLKKFeXbQxH0neQIAssPPfGlyfWSqVAbn7Gth5bKWYFXXd1QZ5eWPulk2a1o9YgQ8yyqoGxrx7Leq2pTs6+Q8S9jS8RTlibF3AeJlBmVCy4jEXK9bdrkx7j2cPGHjPWmwEtDCFJK+AT/Ayyi9VSf/ev88d7kaZ7CM/craV1aHntVooKCLZuy9It8p32LJokgXVz9J9c17+SzH9avJ7yDm3VsgKQH+NHXcIEpvU1xIumqbB9GOFl6zzSHWZ/qVwSiYt8HWJniPY7wVU0IaECf7OjZ10mqn4oFLIXpE2CeXGuApmzjEj9SwzLsTX3luU8fcWBUNKeDn4HsrbpjY+V21znf4FDJnkqeh/j7QQtWe3HMILAq38JZl2Zg8eYXdFs8ealulx21MyWJF/S03++1gR2NmGjD/7pdbC1OkuzVAPvNo=");

        handleArcadeNpc(user.getPlayer(), ArcadeType.BEDWARS_DUO, list.get(3),
                "ewogICJ0aW1lc3RhbXAiIDogMTcwMjgxMDAzNDI0OCwKICAicHJvZmlsZUlkIiA6ICJiYWRkZjIxZTFmNWE0ZGYzOGVjZmNkOTYwY2E0YzA5YiIsCiAgInByb2ZpbGVOYW1lIiA6ICJBbmRlckJUIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzcyZDRhMDM5OWFkODc3ZmNkNDU5NTVmMmQxY2I4OTc3Y2U5NTAwYmJmOGE0ODI4OTY0ZjE2Nzg2Y2Y1NmI2ZGQiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "FZ59Fdmube1foOAGtneurrKwz5r1l3MqwdcEovh+o+TAkXRylsTKhBRegcBn4nPABD+YbVCmyBBSqqB5LqBKY8Lp3q965LQxV5hY/kBcThXBZfCEFpH446CkH+f65a/msvfYuaw9KWwttany1IHIrE6Ijm3Js/SZUrjSMNYbWML612eT3B3+ex3IicPvdPzC6I6kmrE6W3olz0fZuJ4ZM+4FjuryeuVhkOqLJrfJviCIUREJix6X9Mez4PyIb+PBNWalMxXBxHM5l3AkoG9Cz3aX4sDcorRSK6/I7QmCEOllpC6a3l70SvyTDiKIHlIJ4w9NK7PxCEVAZhv/1IGx0E71BXd5DTWGv19cCNiHULxB7VHqS7nTFIKSS6hbK6B6Q6wzZe00UTOGkwnCYh/daJcjmEIhatp+w0KVG9OUDYHXb41Lr2zy40ZdHR2QDpKaH3UYRhd4azqcHAQRi5BATqja+ptcIQK5Txje4AyW9aN+HlMOPt/2AFmAJ563BRxe0+Ni5p46W75sl6iy78IwOsOLko6VuoXrsZBxGCAAJTlujD5w/eNZPMn9tUP5a3kUFFMgCCXQIWz7uNW4rCEbxVXfWwz2mX5KMurqL7Yett6/LqhojhopR8qAg31upRJansFq7gJEc6CKuL+sX7X2HdwpjDRIc6NgV2rbJOXY2gY=");

        handleArcadeNpc(user.getPlayer(), ArcadeType.BEDWARS_TRIO, list.get(4),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NTk0OTY1ODA5OCwKICAicHJvZmlsZUlkIiA6ICJiODU0NWMxMDlhZjE0ZGRjYmY4ZjhmZjg4ZTU2NzI4OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJQdGFrb3B5c2tDWiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9kZWY1YjViNWI5Mjc4YTM0OTI4ZDI2ZGY2NWY0ODRjYWFjZjE3N2I3NzZmMzljMzIxNWYxNDhjZDI3OTM2NmJiIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=",
                "WxynUEOdqHkVprpJrxFIDT7/2WCyVVYOzhQ1kxXXYSfP1e7mPJNDTiDGZG2fQv4mYzK+pIQdEkm1Yrosio3cHdLVHNJ8fyowrV0E8hLf+ctj1Aa7AFM9JDwvWxjUs0peYjHxSeZ5knFSIujx0cCQ7ccZp6lwRJZFb77qnMuiVzsDkehkRQbuDS2J8HvuxZoLC/UEn82S3qL5vlUCXuk/A8nId7i9NK23yOLvzA7s7pELn3B0EvWHUY7tRTHyoqH34dcTZnW0Am1n74exuf5Q9zoi5ayCm6AQvWBvyKhZ2yoM68LQu4i9zx8sDwmvjSoRqszDv57CvLj/KyPjN2cBNY0+WYcOpQXRqastTDjQcJNZhaQ3eYD//4Mz2ZxxNozVRAieeoxU3nVjX3o/UmrBLNK1B2lxciYGOO5ge6oEkWspUO/Yt0sW4VmEI+5VqV/09M4C/ZbJ+qZQ1zZRp86yUoG1v1NU4RlLBj6imOUkKkXm4xa+b0aSAcH/TmMYEbaFU7LOdabZ2e2w9ORokKGn/+ZaTFY1X1MvVomB3MJz053P/0ZOZnteocqltrLC3UGP9uxZGKzUCdwfPzpjr/LLVeqvUygqpgsvn7jvTgIqzm0TByMvh7emzA+BPoeI2CesLXOSCn7fhMqaNejNoxscTeuu7TxBfFq3wAS1L99dRes=");

        handleArcadeNpc(user.getPlayer(), ArcadeType.BEDWARS_QUARTET, list.get(5),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NTk0OTc3MTAwMywKICAicHJvZmlsZUlkIiA6ICI2ZDcwZjM0OGFjODA0MWM5YjY4ZDA4MWUwMTUyNzVjNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJ0ZXN0YWx0MSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mNTI0NTYyODZhNzY4OGQzOTQwZDFjMTg1YzE2MGExMDAwOWU2M2M5N2NkMTc2YWE3YmEwNjYwNmVlYzU2N2JlIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=",
                "eLWLDz45zV78eCwPlBkxh0tzwJlWvx7dIGGRwhznWn+WtAmf4d5gveTwcWx/I6t0pfm/qtqLAhD3NqwFhyt9CXTP0LVUcjU7ZIk6FgQzCeiskiqTJlv+q8OLOJ2dsnJvgqc3KIEqkY7gqAakKmM7f6WQCwkm3hXyMnW9XMFkREZiPPwufqCKrs4+OetQu6M7MGW0oACr/+DNrrUmGVwPPL+uLotbJDle9v8rEnxrOGsXpO9m/0+NZmDYXpBykPMzJ93wy+4KruJsBpnOMpUBB/cjaFsZqgmvXPOzst1wsH2NC+fPc06IBjRxdnk9VRIlJ3xFJlWF3+ayjNfz17aUSVbw2YRJC/o1PQL4fInxXB6qPX14ScWMT6PBKToBHuFPzrvvRZ/gXckkCNcDQrGN9rl606VEBvPszj4GYQmoyI4aQTKcQ2KqcfMguqKtvI6aoDQvUbvkcLjMza3svqGSLKYe/niKEu6zl+nP0HCLdIWxz/0AAjCVX7Ux2HO4Jd7YmlPgfDgIMHctGApeS1gzU6szIIG6TuztNaG50UoBmvlMUlsov/X5/UnAaeXdQebihM7TZzpGJ/vE4cAqVrQUQ3UYy7j7daybju4CpeoVDf5Y61lUQPjI/PYkJHeCald0cB9WlZkFPrF3Sxj5nutJZ/fMmVzEGn7gPBGBv2QBQNc=");

        // NPC Ranked
        NpcClient ranked = handleNpc(user.getPlayer(), "Ranked", list.get(6),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NjIwMjIzNTk1MCwKICAicHJvZmlsZUlkIiA6ICI0NmNhODkyZTY4ODA0YThmYjFkYzkwYjg0ZTY5ZjVmZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJPbG8xNjA2IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzdkMzY3M2E0M2E0MWViM2IxYjlmNDc5YmIxYWMwZGU0ZGVmOGQyNjcxNmE4YzFiY2Y0M2U5OGI4MjU0ZjA5MzUiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "XhXz1rGr9P6wwMyeDeuZUD0PN9iW4JomrBZl380rJJDQMfEFs+dDEqlOgvTPlJJLPWhEp4FpxJ2BnFskLTbcf2V7CQXvndUGlpuh3SA0ZiH+e65D8IVfdJ7nTYbXKMmWVYeY2WU6Wu83E+MnvCvf/AblGnRysEKlxnspOq/DbTs6XTtHh/WEO0veH01maiIaT9gRHSQYBRkQgbhbEi9W/wjo64rdLgPPjp7vx5ug4abPcfL2pchoG9tpYLyOWJZH2HkI9c714msG0plsC8V69TT0wgNX0BJ8bkBbHwUIiAvCpj4pAN0E4CzmiaLpTqXlVdSJ/tCMgDESXj5RrwIwdFaclIrKIFtLXprBwWZz/gFcX7R6UY5bKVI1upZ4fw7/FbhmM0jPSDtaaItEzqLuO5auGHE4UBjb/AAFqYjko2KuAHDI3jm0nZzMbW7sTiA8u/gHU6HIgoWfCqbnXc6qaBy483v6n8KtOYvQwpkNHnljATBlnJqpFMCLLFQ/e19iik7+J2s1Utp8ipHWMocPNua2DoV6KmTLv1vyD1BaM1tT/wkodEPeOKD8jPHM4KKkqFJD1nTzrGnX7WUsjTXBsubi7RJBdCqAwWsG5PM3TJq9hNEtTTSncchTRS/TeCCJUxqwzOgU09UW6poKkdlKq6CFQG+Xmvbw8I+PmrnZqkA=",
                true);

        ranked.setContact(true);
        ranked.setTouch((target, action) -> new BedRankedMenu(target).build());

        // NPC de Versus
        NpcClient versus = handleNpc(user.getPlayer(), "1V1/2V2/3V3/4V4", list.get(7),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NTk0OTgxNDI4MiwKICAicHJvZmlsZUlkIiA6ICJmNzM0MmExODMxZDA0ZDA5ODc4Y2ViOTVmOTUxYTllMSIsCiAgInByb2ZpbGVOYW1lIiA6ICJOb3RNMWtzIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2Y0MDdkNGE2NDkwNTFlZTU1ZTU2ZjMzMTFkNzgzNjZlMThiY2E0NGI5M2JhNmFkMzdiZWNmMTk1Nzc3N2RkNzMiCiAgICB9CiAgfQp9",
                "srQr6R4fJTDxr8tci0+5lzKL9bKb5kK3bc/KjQf4s1vObOoRWD4a5qMonsM+wHoeKXzwomzZcW88h1pDWZpZT+2Nhymf1jvyV9BSh1KW61ZoWt1CfMVJQU+dplcVeeV+tlWu+8WyM8S2qAPSiNMVqK4dR5GeUawIihj15jxB0AjywBkdKlrd3IwpzW/gd43/O1vuAHgM40cG1casTH7oAkS9cNLnraySzwM9Z2TQBhw4kEtYt+sfpOIEeir3tHMrasV5ZoJC4yunZZ2Ay2uBnvHN5At7SL5po9QtUc7ZQUyCFKOMRK0H9sH7ULy/iUpIO9xYIib9Qb/xuBXwNkZV/lsShWtQSPSQSI+nQwQcA5httytytfa/Cxvt4PdiMM0RZ/HKhQNeBbHnz0cQYCTu5QPYmdzCHuhJIRHbWoxvtWfl2pFbhMDve3YIIX0xAXr/hmLNddk0p3zb00Ip9N7HQ29xCBoogBtDcLh4V39ERyzrAWzHdn5Uh0k1KpYUxIdkCFF+1zKdu4qz+S0vz0jU5EGxJ/AzlRUB+EhuxSH1TuEVkl3rhN8XiARkk2sPFTWV6unhgkB4sd5JG9215nplcWQBJdsw3E0NYr7HaAqiTV8Nbe/xNUB9X08Cgb7CZoy+5oQJG8Fv+VfV+V176VB3S8ciNI+rxDcTrJ4a4OuJ4As=");

        versus.setContact(true);
        versus.setTouch((target, action) -> new BedVersusMenu(target).build());

        handleArcadeNpc(user.getPlayer(), ArcadeType.BEDWARS_EVENT_EXPLOSIVE_SOLO, list.get(8),
                "ewogICJ0aW1lc3RhbXAiIDogMTczNDUzODMyMTUyOCwKICAicHJvZmlsZUlkIiA6ICJmMTA0NzMxZjljYTU0NmI0OTkzNjM4NTlkZWY5N2NjNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJ6aWFkODciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjlhYjk2OGVkZDkwMDc5YTU4NmQ5MGQ2NmFhYzZiNWY4Yjc4ZTc1YzQ0NzkzNjcwZTdmYjkwNTdjMmQ0OTNiOCIKICAgIH0KICB9Cn0=",
                "ARW3W0szLAOpNssxl0UH7IBQs3p3dwFPmTbg8PyK6Si7HevR101Ea29k37b3dnsINMrhYAvEgHBRkydMRdVGIV3plEpU5MkVFvKK1EodVVffynB1HVnPsdWoyTm+ozKcKRpARGF5/Ak56X726VKAPBo4Xq4lwzBLU+HvJ3z2/38hDtz02y4Wd3BYNBzdaUYJUR2QJOdTuS3So8B2r5FbefwN9OMGQjtVuBS3GQwUW9csM5tm1q24CqbYeG+sN1kmKFeYJXDLYWLiiAE8MS5/KY3h0ag7crcCr3FQjC96zBmBGKYUNsNLpAnpkkqrXx3qF9Y89b8A9cuOYIEPvd2YQzVYIlsJuHRh9eGmvjwB2HZAkSpJ+iST7dNm/fKqGm2tE4PMUXouZRBicllWyuJuXCDauI13J49GJ+myCE93P66zoxujdM4vR+zTbB9Lg2jQopJRS/CbVoGYNvcaoVELSMfS7bRCMws7cPLcC8OVFM0xuCy5CRgQCHiJDAWH3tzsJgjjcHKEyBFtZ/ffBIa0Bl1lVWvdoz8oSgP97ZCeeaISUkZanMXlDir/uh26XGP39/6/50WEKULGrkDkDRVpHHuh1mZxaoJOQow7EobIBkevHDxdpIvV59o42LUx5siP2vpAg832jvZSeeMMd2zWOoxoLft2v1xSbHDH31qZI6Q=");

        handleTopNpc();
    }

    @Override
    public void handleArcadeNpc(Player player, ArcadeType arcade, Location location, String value, String signature) {
        NpcClient npc = BukkitEngine.getManager().getNpc().spawnClient(player, location, value, signature);

        npc.setContact(true);
        npc.setTouch((consumer, action) -> new BedNormalNavigationMenu(consumer, arcade, null).build());

        npc.display();

        HologramClient hologram = BukkitEngine.getManager().getHologram().spawnClient(player, arcade.id(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + arcade.getName().toUpperCase(),
                "§e" + Util.formatNumber(arcade.getPlayingNow()) + " jogando."
        ));
    }

    protected void handleLeaderboards(User user) {
        Player player = user.getAccount().player();

        BedMember member = user.getMember(BedMember.class);

        new BedLevelLeaderboard(player, getLocation(user.getHost().getWorld(), "leaderboard_level")).handle();
        new BedRankLeaderboard(player, getLocation(user.getHost().getWorld(), "leaderboard_rank")).handle();
        new BedWinsLeaderboard(player, getLocation(user.getHost().getWorld(), "leaderboard_wins")).handle();
        new BedFinalKillLeaderboard(player, getLocation(user.getHost().getWorld(), "leaderboard_kill")).handle();

        // Renderizar mais estatísticas no holograma de "Suas Estatísticas"
        Location statsLocation = getLocation(user.getHost().getWorld(), "npc_stats");

        if (statsLocation != null) {

            HologramClient details = BukkitEngine.getManager().getHologram().spawnClient(player, "stats-details",
                    statsLocation.clone().add(0, 2.3, 0));

            int xp = member.isProfile(ProfileType.NORMAL)
                    ? member.getInfoLevelXp()
                    : member.getEloXp(),
                    minXp = member.isProfile(ProfileType.NORMAL)
                            ? member.getMinXpLevel()
                            : member.getNextElo() != null ? member.getNextElo().getMinXp() : member.getElo().getMinXp();

            details.setText(Arrays.asList(
                    member.isProfile(ProfileType.NORMAL) ? "Seu nível: " + member.getLevelId() : "Seu rank: " + member.getElo().getFullName(),
                    "§f[" + Util.createProgressBar(ChatColor.GREEN, ChatColor.DARK_GRAY, Constant.SQUARE_SYMBOL, xp, minXp, 10) + "§f] " +
                            "§7(" + Util.formatNumberWithLetter(xp) + "/" + Util.formatNumberWithLetter(minXp) + ")",
                    "",
                    "Vitórias: §a" + Util.formatNumber(member.getTotalWins()),
                    "Kills: §a" + Util.formatNumber(member.getTotalKills()),
                    "Kills finais: §a" + Util.formatNumber(member.getTotalFinalKills()),
                    "",
                    "Winstreak: §a" + Util.formatNumber(member.getTotalWinstreak())
            ));

            details.spawnTo(player);
        }
    }

    protected void handleTopNpc() {
        // TOP RANK do Bed Wars
        List<BedMember> topList = Engine.getBedData().ranking("context.eloXp", 3)
                .stream()
                .limit(3)
                .toList();

        int index = 1;
        for (BedMember member : topList) {
            if (member == null) continue;

            Account account = member.getProfile();

            if (account == null) continue;

            User user = (User) User.of(account.getId());
            if (user == null) return;

            Location location = getLocation(user.getHost().getWorld(), "npc_top_" + index);

            if (location == null) continue;

            if (index == 1 && BukkitEngine.getManager().getHologram().notExistsServer("top_rank")) {
                HologramServer server = BukkitEngine.getManager().getHologram().spawnServer("top_rank",
                        location.clone().add(0, 1.5, 0));

                server.setText(Collections.singletonList("§6§lTOP RANK COMPETITIVO"));
            }

            boolean notExists = BukkitEngine.getManager().getNpc().notExistsClient(user.getPlayer(), "npc_top_" + index);

            int finalIndex = index;
            NpcClient npc = notExists
                    ? BukkitEngine.getManager().getNpc().spawnClient(user.getPlayer(), location, account.getSkin().getValue(), account.getSkin().getSignature())
                    : BukkitEngine.getManager().getNpc().getClients(user.getPlayer()).stream().filter(f -> f.getTag().equalsIgnoreCase("npc_top_" + finalIndex)).findFirst().orElse(null);
            if (npc == null) return;

            if (notExists) {
                npc.setTag("npc_top_" + index);

                npc.setContact(true);

                npc.display();
            } else
                npc.updateTexture(new Property("textures", account.getSkin().getValue(), account.getSkin().getSignature()));

            HologramServer hologram = BukkitEngine.getManager().getHologram().notExistsServer("npc_top_" + index)
                    ? BukkitEngine.getManager().getHologram().spawnServer("npc_top_" + index, location)
                    : BukkitEngine.getManager().getHologram().getServer("npc_top_" + index);

            hologram.setText(Arrays.asList(
                    (index == 1 ? "§a" : index == 2 ? "§e" : "§c") + index + "º",
                    "§fRank: " + member.getElo().getFullName() + " §7(XP: " + Util.formatNumberWithLetter(member.getEloXp()) + ")",
                    account.getGroup().getColor() + account.getName()
            ));

            index++;
        }
    }

    public void buildHeadRotation(Player player, Location location) {
        /* Caso a localização existir, criar a cabeça */
        location = location.clone().add(0, 1.5, 0);

        ItemStack helmet = new ItemStack(Material.EMERALD_BLOCK);

        location = location.clone().add(0.5, 0, 0.5);

        HologramClient hologram = BukkitEngine.getManager().getHologram().spawnClient(player, "emerald-" + StringUtil.generateExclusiveCode(5), location);

        hologram.setText(Collections.singletonList(""));

        hologram.addAnimatedRow(helmet);
    }

    @Override
    public void chat(Player player, String message) {
        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        BedMember member = user.getMember(BedMember.class);

        if (member == null) {
            player.sendMessage("§cNão foi possível recolher os seus dados. Contate um administrador!");
            return;
        }

        Medal medal = account.getMedal();

        Elo elo = member.getElo();

        Engine.getAccountController().list().forEach(target -> {
            TextComponent text = new TextComponent(
                    (member.isProfile(ProfileType.NORMAL)
                            ? member.getLevelId()
                            : elo.getChat())
                            + (!account.isUsingMedal(Medal.none()) ? " " + medal.getColoredSymbol() : "")
                            + " " + account.getTag().getByPrefix(target.getTagPrefix()) + account.getNickname() + ": ");

            text.addExtra(account.isAllowColoredChat() ? "§f" + Util.color(message) : "§7" + message);

            target.send(text);
        });
    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(1.8).setY(0.6);
    }

    private static final Set<ArcadeType> RANKED_TYPES = Set.of(
            ArcadeType.BEDWARS_RANKED_SOLO, ArcadeType.BEDWARS_RANKED_DUO, ArcadeType.BEDWARS_RANKED_TRIO, ArcadeType.BEDWARS_RANKED_QUARTET
    );

    @EventHandler
    public void onHologramUpdate(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.TICK)) {
            if (event.getTicks() % 6000 == 0)
                handleTopNpc();
        }

        if (event.isType(UpdateType.SECOND)) {
            for (HologramClient client : BukkitEngine.getManager().getHologram().getClients()) {
                Player player = client.getReceiver();
                if (player == null || !player.isOnline()) continue;

                if (client.getTag().equalsIgnoreCase("Ranked")) {
                    HologramClient competitive = BukkitEngine.getManager().getHologram().getClient(player, "Ranked");

                    if (competitive != null) {
                        int onlinePlayers = 0;

                        for (ArcadeType rankedType : RANKED_TYPES)
                            onlinePlayers += Engine.getArcadeData().getCurrentPlayers(rankedType);

                        if (!competitive.getRows().isEmpty() && competitive.getRows().size() >= 2)
                            competitive.setText(competitive.getRows().size() - 1, "§e" + onlinePlayers + " jogando.");
                    }
                }

                if (client.getTag().equalsIgnoreCase("versus")) {
                    HologramClient versus = BukkitEngine.getManager().getHologram().getClient(player, "1V1/2V2/3V3/4V4");

                    if (versus != null) {
                        int onlinePlayers = 0;

                        for (ArcadeType arcade : ArcadeType.list(arcade ->
                                arcade.getServer().equals(ServerType.BEDWARS) && arcade.name().contains("VERSUS"))) {
                            onlinePlayers += Engine.getArcadeData().getCurrentPlayers(arcade);
                        }

                        if (!versus.getRows().isEmpty() && versus.getRows().size() >= 2)
                            versus.setText(1, "§e" + onlinePlayers + " jogando.");
                    }
                }
            }
        }
    }
}