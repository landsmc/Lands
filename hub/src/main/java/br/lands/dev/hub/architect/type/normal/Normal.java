package br.lands.dev.hub.architect.type.normal;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerSendRequesterMessage;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.client.HologramClient;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.api.npc.list.client.NpcClient;
import br.lands.dev.engine.bukkit.api.npc.list.server.NpcServer;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.hub.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class Normal extends Architect {

    public Normal() {
        super(ServerType.HUB);
    }

    @Override
    public void handleSidebar(User user) {
        Account account = user.getAccount();

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle(Constant.SERVER_TITLE);
        sidebar.blankRow();
        sidebar.addRow("rank", "Rank: " + account.getGroup().getColoredName());
        sidebar.blankRow();
        sidebar.addRow("room", "Lobby: §7#" + (Engine.getServerId() <= 0 ? 1 : Engine.getServerId()));
        sidebar.addRow("players", "Jogadores: §a" + Engine.getServerData().getOnlinePlayers());
        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(account);
    }

    @Override
    public void handleEntities(User user) {
        List<Location> locations = getLocationsByKey(user.getHost().getWorld(), "npc_bw", "npc_aquatic", "npc_practice", "npc_pvp", "npc_rankup", "npc_manoel", "discord_head");

        if (locations.isEmpty()) return;

        // Manoel
        handleManoelNpc(user.getPlayer(), locations.get(5));

        // Discord Hologram
        HologramClient discord = BukkitEngine.getManager().getHologram().spawnClient(user.getPlayer(), "discord_head", locations.get(6));

        discord.setText(List.of("§9gg/" + Constant.SERVER_NAME.toLowerCase() + "mc"));

        discord.setTouch((player, type) -> player.sendMessage("§eEntre em nosso §6Discord §bhttps://" + Constant.SERVER_DISCORD));

        NpcClient bedwars = handleClientNPC(user.getPlayer(), ServerType.HUB_BEDWARS, locations.get(0),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NTk0OTQzMjA4MiwKICAicHJvZmlsZUlkIiA6ICJkZTE0MGFmM2NmMjM0ZmM0OTJiZTE3M2Y2NjA3MzViYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJTUlRlYW0iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjAyMmRhZjY5NjA3ODI3OWQ4Y2NkMTI3NGNjMGVkMWExMWIzNmFiYzRjYzdlOTAwMjFkMWFlZjE1NmQ1YjU5MSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
                "QANFkY1Toeq0WemWrnwrjTJrbjJE+/VT6HWjEomipIe4zycjjjPcYSrS4jY4lESBwRUhXwzKqlSdWWtSl1exRunAAUYCCm6fDF+2p85aicYvAcy14lvkna+oMoJScjNsFOyEXX3qxaBRxaUYgjZaH0ULh4qofPhBnJcA2LsV46lMHoz+5E7J2gKoOoP4pxCDJC02WJFaeNN2EFJ6CsUKYJRhENSJaLoRvEzJQLl926iq+r5R0gAQ5mNpmXdZOhjLKKFeXbQxH0neQIAssPPfGlyfWSqVAbn7Gth5bKWYFXXd1QZ5eWPulk2a1o9YgQ8yyqoGxrx7Leq2pTs6+Q8S9jS8RTlibF3AeJlBmVCy4jEXK9bdrkx7j2cPGHjPWmwEtDCFJK+AT/Ayyi9VSf/ev88d7kaZ7CM/craV1aHntVooKCLZuy9It8p32LJokgXVz9J9c17+SzH9avJ7yDm3VsgKQH+NHXcIEpvU1xIumqbB9GOFl6zzSHWZ/qVwSiYt8HWJniPY7wVU0IaECf7OjZ10mqn4oFLIXpE2CeXGuApmzjEj9SwzLsTX3luU8fcWBUNKeDn4HsrbpjY+V21znf4FDJnkqeh/j7QQtWe3HMILAq38JZl2Zg8eYXdFs8ealulx21MyWJF/S03++1gR2NmGjD/7pdbC1OkuzVAPvNo=");

        bedwars.setHand(Item.of(Material.BED));

        NpcClient aquatic = handleClientNPC(user.getPlayer(), ServerType.HUB_AQUATIC, locations.get(1),
                "ewogICJ0aW1lc3RhbXAiIDogMTcxMjI5NjY5Nzc2MywKICAicHJvZmlsZUlkIiA6ICI3MDQwNmZmYjcyMDM0YTMyOGE0OWIwZWE4MTEwOTk0OCIsCiAgInByb2ZpbGVOYW1lIiA6ICJLaXJpdHJvc3MiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY2OGZlNDU0ZDYyOTEwYTJhNTY4NmQ4MjFkM2Y4YjFlODk2NjMyNjQyYjkzZTBmMzNlZThkNGNjZGNjNDkyOSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
                "FPZOjeux6HX3o8+p10wOJ5xdk9l9bTBX5bus+2hJ3CEb66AsRYoxeMSDwIKy3DbsemJ/wJ6Qv8FTddihdRb1zifJSLAtqaMZ9TlV6jplExzqKS2qQUtOVNKo1ET0/av9hzg3qPrQSPTZ69JCpmJWOfzgHKCi2I6AYhzexjHIYVG9iRpnMWK2fmnvbROhpnSUy1RXIEWzS2dSDV+ZtvztD7PaGcOBg04pNxitaLYEFyiXw63j2kCr4BtVME6Ew5EewYxQPe/f9if6hsBE3/uvmdZfg5UmyNXTEodVv0AL8LrVu1MFeP4NfY08CYvrqycw3WOC+7t7QAykHwg8KqhO90buhQiQcr+U2VdHssJ9AxlYLUwSkh9EbNH8uuM6XeheB+gzj5dIc/KUQgjohQCMEgmrErKjTFqbtwDOqXloHU4xjYetGRietVRu7NlT6hlLpjABXSr6a+m8lLFk+YCgvnud7eKsFh4+a094jG+xjCmJz1+7vCfEb5mc1uof9Cr8i6a4TIzDA/5oW/nQLxC3wpgd065h6dzFblPx9ntcspNiGrfvbWTZnaJclE2PRVmKE/Fn2W3sEHArn9bnuUzSwLwKp9eTtXG8oeVuSZGA0jTgzdalXhstcOOpPSpu3OOiXTHjOi9rIEoVIrTXZMsqwrXfJSzfTdbxgCzGtQF54tc=");

        aquatic.setHand(Item.of(Material.WOOL, 11));

        NpcClient practice = handleClientNPC(user.getPlayer(), ServerType.HUB_PRACTICE, locations.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTcxMzk2NzAxMTQyMCwKICAicHJvZmlsZUlkIiA6ICI2OGQyMTg3MDBlYmU0YTliYWU0OTcyNTg3ZDIzNzA4OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJzbGVlcG5vdGZvcm1lIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzI3YTFiNmUwZDY0MzgzNzJmZjZlMjQ3MjRiZjI4ZDk5ODllZjY0YmM0ZTAyNjA4ZWZjY2MxMDNkMjllYjBiMjAiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "ayK7tsPF6Emz/rbG93c4Ou7TJ5ZHCvil+DVTLpgmbHWwMv9G7Nr1079sRTWVKSXcMxCpEr8jyaUIYt12R2RRNOJmFZfNdJ+hBpWbbxuu7e4tduvXyAcamwWO0IR5WCzqiRsIp68HqX61I7I+SlUQ13zFkMGlPnPbXOvmYk+Fhmg0GhWpPN9ioMB8qUhKsBUcdlAcCVP0tFaBhD4TzDy2vGgdEo2w9k4IVTBLPuoJBFajGQr2wJ5ItYe0d56rtv8PlCJ3108KZlli6SkdbKdRJWEByV9tKOmwL9T2CqBjF655O0DwddmLg1GTudi+VsUQ7UYDQoly1zAaLheFtjCsktz6GNNfYUztJ7Sbn12qhp+M0Ali9Qc2wI/cY431+kREd9ajJmKXIYNr05knWe4janJcB1wQOkuSjff7CenLNN2ScznZpg6fFmS8hnLYW6VqZ87WiuMS4CBDBOk6Xdsna63UebK+ym/H1aNqyWpr3X2+v1JgrbdmmNPxzkfNimIPwoU0XB0sb7fUvhPFUlIjXBn2MYnGt+QnI2+Orq9y3e/TMom4kycqv1M/QB4KxrzxVsZ4ht0KViIlNa0wB25CenMaL23ujCglYS6SOZC1xayVqRD+fP/RQMZXPWVVbxe2F0cMJgT23ruJPv5bGjENAPNjl1gfZevhJnnLTKTs0nc=");

        practice.setHand(Item.of(Material.DIAMOND_SWORD));

//        NpcServer pvp = handleServerNpc(ServerType.HUB_PVP, locations.get(3),
//                "ewogICJ0aW1lc3RhbXAiIDogMTY2ODYwMjIxNDY4MSwKICAicHJvZmlsZUlkIiA6ICJiMDU4MTFjYTdmNDk0YTM5OTZiNDU4ZjcwMmQ2MzJiOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJVeWlsIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2MwZTIyNTFlMzc0OTc4NzRhNTEwM2UyMzIyNjczM2UyYWJlN2JmMzFmNTA4NWMwY2UwNTczMjQ4NDI3YzVhYzUiCiAgICB9CiAgfQp9",
//                "PnIIR2ndXydaBN7aCb9IhcS/7IzkGoFgf/aIjdlXQufwvUYtwjo6GQawlkBkDD42ukcMxWOumDjiwKZWKRuhHGg4MFveKt7M4Qbu5uK8WnDxPFJAcqBTo8akFIMKowx3pAgl9VwLsQNJblEg+YCMJzU2iEkMhx6n0AZ+cWrceLwg1XjtG7b07rSoX1iWwOMBKFseHI59QDLwHYFR2EfIg9Jp7XmOhVqZ0HU9jPtADddd94JcJlz/COaKRwzUmr9GMKCz46dhK8it/kXLCa/FXS8mvDQsor5rHGQbV0RgOnbNSwxonD8/hoIlHT3c3oPe5LwVusqwmX5FNfpL29jKwPH95lNzVlDmt/BEXMuL8mNxGPyxB4OhYaMFRvFeflF9Z+oZupkf1x3v2StL00umjGzQqu9oOAIp64ERrlBUD6TNJkwyq5H98EoHlbtV72XdvaTc+n1/YAE6+r2thQLoZ5OudcMRny3VwGl4G1mkgUfP6+LvgoFJRaSpHzzmJGp0JouDCCOb4AN1e/YjVDWm8zb1GfAdBdq4okEWV+QViNwarRiBDpFUAgiQCV1DKuVo7HgUt95XSKL3fGo07m/ZL2ksZfWJxh7ZnjZb6KzBIhOyMKOISbdivSy6Fg5iuPx1m1KbfCwVXGnmxdZQb3B0uyRAYoCM+R6HS5WCiqWbbPU=");
//
//        pvp.setHand(Item.of(Material.IRON_CHESTPLATE));
//
//        NpcServer rankup = handleNpc("rankup", locations.get(4), (player, action) -> new ServerSendRequesterMessage(player.getUniqueId(), "rankup").submit(),
//                List.of("§6§lRANKUP", "§e0 jogando."),
//                "ewogICJ0aW1lc3RhbXAiIDogMTczOTY0MzgzMTI2OCwKICAicHJvZmlsZUlkIiA6ICJiMGQ0YjI4YmMxZDc0ODg5YWYwZTg2NjFjZWU5NmFhYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNaW5lU2tpbl9vcmciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjQ1YmJmNzMzNGVhZjg4ZTRiNDgwNmUxN2QwZjM0MjU5MWEzZjU5YjVjNWU3NGIyMzgzODE1ZTRlNjg3NWRhZiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
//                "Jb5/6ij6db4+eb7hEd0Fz1zbhClPm01FUVspNUmeVXrpyiLLt2InI+/V05C1njh9a7f5dazPzY8v/NIwhAR/QFrlXkqM+fKvogczqDZNLRTjZQVFvfXu53YhrsKmWUZHUGkZMvmz2quQQoQ2YkJBbC5u1pefFIUdAWxkPiP9R7hLntyZb5kqVxFkgxe8GC9ePD5SvdUvg/vTldENYtiLUorbt/viH9JqtAlm+/eUx4zifrZZnNY2MJfmXRwRHNfCHYYYe9+UnMrLezM93qr+5PkRZg3+uViPrxmP7Gn5bvRz0sNNbmwDZo4pgQIBmmqKu142lwPB30bCOuTLW1YzxM/OY7/s0MaQ2C/bdk6XQeKO1VmbuBK9Zw4IsiDPDtOTblzKydu3Dk1cebr1qiK0cF3djTHutPpC4U51ChfI3gcOCPhv2vNtH+/zv92UgIvDY3nZDIhriZe5ImemmZnH0sqU6uTjTmIG8MDkGVRbojBW/9L76PznC1NQd5+p40NsF339EhfjxzSOfN2EVSPVVUOKv2N6b2EjfD/ttgUHtGn3jJWfWqch1IORBRnyvF5THsPsE+kQ2RaRQNV0vh/caajil8s+7jibf0blkheTPrJ6a4Xo/cB5O/qhbU3w/HRqQb13auvBw8y5nzbWAavRnRTgEhzAbbl9LtqyDug7hQ4=");
//
//        rankup.setHand(Item.of(Material.DIAMOND_PICKAXE));
//
//        rankup.setContact(true);

    }

    @Override
    public void chat(Player player, String message) {
        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        Medal medal = account.getMedal();

        Engine.getAccountController().listUnblocked(account).forEach(target -> {
            String builder = (!medal.isNone() ? medal.getColoredSymbol() + " " : "") +
                    account.getTag().getByPrefix(target.getTagPrefix()) + account.getNickname() + ": " +
                    (account.isAllowColoredChat() ? "§f" + Util.color(message) : "§7" + message);

            target.send(builder);
        });
    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(2.1).setY(0.6);
    }
}
