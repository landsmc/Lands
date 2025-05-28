package br.lands.dev.hub.architect.type.normal;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerSendRequesterMessage;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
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

        sidebar.addRow("id", "§8" + getId());
        sidebar.blankRow();

        sidebar.addRow("rank", "Rank: " + account.getGroup().getColoredName());
        sidebar.blankRow();

        sidebar.addRow("room", "Lobby: §7#" + Engine.getServerId());
        sidebar.addRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(account);
    }

    @Override
    public void handleEntities() {
        List<Location> locations = getLocationsByKey("npc_bw", "npc_aquatic", "npc_practice", "npc_pvp", "npc_rankup", "npc_manoel", "discord_head");

        if (locations.isEmpty()) return;

        // Manoel
        handleManoelNpc(locations.get(5));

        // Discord Hologram
        HologramServer discord = BukkitEngine.getManager().getHologram().spawnServer("discord_head", locations.get(6));

        discord.setText(List.of("§9gg/" + Constant.SERVER_NAME.toLowerCase() + "mc"));

        discord.setTouch((player, type) -> player.sendMessage("§eEntre em nosso §6Discord §bhttps://" + Constant.SERVER_DISCORD));

        NpcServer bedwars = handleServerNpc(ServerType.HUB_BEDWARS, locations.get(0),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NTk0OTQzMjA4MiwKICAicHJvZmlsZUlkIiA6ICJkZTE0MGFmM2NmMjM0ZmM0OTJiZTE3M2Y2NjA3MzViYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJTUlRlYW0iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjAyMmRhZjY5NjA3ODI3OWQ4Y2NkMTI3NGNjMGVkMWExMWIzNmFiYzRjYzdlOTAwMjFkMWFlZjE1NmQ1YjU5MSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
                "QANFkY1Toeq0WemWrnwrjTJrbjJE+/VT6HWjEomipIe4zycjjjPcYSrS4jY4lESBwRUhXwzKqlSdWWtSl1exRunAAUYCCm6fDF+2p85aicYvAcy14lvkna+oMoJScjNsFOyEXX3qxaBRxaUYgjZaH0ULh4qofPhBnJcA2LsV46lMHoz+5E7J2gKoOoP4pxCDJC02WJFaeNN2EFJ6CsUKYJRhENSJaLoRvEzJQLl926iq+r5R0gAQ5mNpmXdZOhjLKKFeXbQxH0neQIAssPPfGlyfWSqVAbn7Gth5bKWYFXXd1QZ5eWPulk2a1o9YgQ8yyqoGxrx7Leq2pTs6+Q8S9jS8RTlibF3AeJlBmVCy4jEXK9bdrkx7j2cPGHjPWmwEtDCFJK+AT/Ayyi9VSf/ev88d7kaZ7CM/craV1aHntVooKCLZuy9It8p32LJokgXVz9J9c17+SzH9avJ7yDm3VsgKQH+NHXcIEpvU1xIumqbB9GOFl6zzSHWZ/qVwSiYt8HWJniPY7wVU0IaECf7OjZ10mqn4oFLIXpE2CeXGuApmzjEj9SwzLsTX3luU8fcWBUNKeDn4HsrbpjY+V21znf4FDJnkqeh/j7QQtWe3HMILAq38JZl2Zg8eYXdFs8ealulx21MyWJF/S03++1gR2NmGjD/7pdbC1OkuzVAPvNo=");

        bedwars.setHand(Item.of(Material.BED));

        NpcServer aquatic = handleServerNpc(ServerType.HUB_AQUATIC, locations.get(1),
                "ewogICJ0aW1lc3RhbXAiIDogMTcxMjI5NjY5Nzc2MywKICAicHJvZmlsZUlkIiA6ICI3MDQwNmZmYjcyMDM0YTMyOGE0OWIwZWE4MTEwOTk0OCIsCiAgInByb2ZpbGVOYW1lIiA6ICJLaXJpdHJvc3MiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY2OGZlNDU0ZDYyOTEwYTJhNTY4NmQ4MjFkM2Y4YjFlODk2NjMyNjQyYjkzZTBmMzNlZThkNGNjZGNjNDkyOSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
                "FPZOjeux6HX3o8+p10wOJ5xdk9l9bTBX5bus+2hJ3CEb66AsRYoxeMSDwIKy3DbsemJ/wJ6Qv8FTddihdRb1zifJSLAtqaMZ9TlV6jplExzqKS2qQUtOVNKo1ET0/av9hzg3qPrQSPTZ69JCpmJWOfzgHKCi2I6AYhzexjHIYVG9iRpnMWK2fmnvbROhpnSUy1RXIEWzS2dSDV+ZtvztD7PaGcOBg04pNxitaLYEFyiXw63j2kCr4BtVME6Ew5EewYxQPe/f9if6hsBE3/uvmdZfg5UmyNXTEodVv0AL8LrVu1MFeP4NfY08CYvrqycw3WOC+7t7QAykHwg8KqhO90buhQiQcr+U2VdHssJ9AxlYLUwSkh9EbNH8uuM6XeheB+gzj5dIc/KUQgjohQCMEgmrErKjTFqbtwDOqXloHU4xjYetGRietVRu7NlT6hlLpjABXSr6a+m8lLFk+YCgvnud7eKsFh4+a094jG+xjCmJz1+7vCfEb5mc1uof9Cr8i6a4TIzDA/5oW/nQLxC3wpgd065h6dzFblPx9ntcspNiGrfvbWTZnaJclE2PRVmKE/Fn2W3sEHArn9bnuUzSwLwKp9eTtXG8oeVuSZGA0jTgzdalXhstcOOpPSpu3OOiXTHjOi9rIEoVIrTXZMsqwrXfJSzfTdbxgCzGtQF54tc=");

        aquatic.setHand(Item.of(Material.WOOL, 11));

        NpcServer practice = handleServerNpc(ServerType.HUB_PRACTICE, locations.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTcxMzk2NzAxMTQyMCwKICAicHJvZmlsZUlkIiA6ICI2OGQyMTg3MDBlYmU0YTliYWU0OTcyNTg3ZDIzNzA4OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJzbGVlcG5vdGZvcm1lIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzI3YTFiNmUwZDY0MzgzNzJmZjZlMjQ3MjRiZjI4ZDk5ODllZjY0YmM0ZTAyNjA4ZWZjY2MxMDNkMjllYjBiMjAiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "ayK7tsPF6Emz/rbG93c4Ou7TJ5ZHCvil+DVTLpgmbHWwMv9G7Nr1079sRTWVKSXcMxCpEr8jyaUIYt12R2RRNOJmFZfNdJ+hBpWbbxuu7e4tduvXyAcamwWO0IR5WCzqiRsIp68HqX61I7I+SlUQ13zFkMGlPnPbXOvmYk+Fhmg0GhWpPN9ioMB8qUhKsBUcdlAcCVP0tFaBhD4TzDy2vGgdEo2w9k4IVTBLPuoJBFajGQr2wJ5ItYe0d56rtv8PlCJ3108KZlli6SkdbKdRJWEByV9tKOmwL9T2CqBjF655O0DwddmLg1GTudi+VsUQ7UYDQoly1zAaLheFtjCsktz6GNNfYUztJ7Sbn12qhp+M0Ali9Qc2wI/cY431+kREd9ajJmKXIYNr05knWe4janJcB1wQOkuSjff7CenLNN2ScznZpg6fFmS8hnLYW6VqZ87WiuMS4CBDBOk6Xdsna63UebK+ym/H1aNqyWpr3X2+v1JgrbdmmNPxzkfNimIPwoU0XB0sb7fUvhPFUlIjXBn2MYnGt+QnI2+Orq9y3e/TMom4kycqv1M/QB4KxrzxVsZ4ht0KViIlNa0wB25CenMaL23ujCglYS6SOZC1xayVqRD+fP/RQMZXPWVVbxe2F0cMJgT23ruJPv5bGjENAPNjl1gfZevhJnnLTKTs0nc=");

        practice.setHand(Item.of(Material.DIAMOND_SWORD));

        NpcServer pvp = handleServerNpc(ServerType.HUB_PVP, locations.get(3),
                "ewogICJ0aW1lc3RhbXAiIDogMTY2ODYwMjIxNDY4MSwKICAicHJvZmlsZUlkIiA6ICJiMDU4MTFjYTdmNDk0YTM5OTZiNDU4ZjcwMmQ2MzJiOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJVeWlsIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2MwZTIyNTFlMzc0OTc4NzRhNTEwM2UyMzIyNjczM2UyYWJlN2JmMzFmNTA4NWMwY2UwNTczMjQ4NDI3YzVhYzUiCiAgICB9CiAgfQp9",
                "PnIIR2ndXydaBN7aCb9IhcS/7IzkGoFgf/aIjdlXQufwvUYtwjo6GQawlkBkDD42ukcMxWOumDjiwKZWKRuhHGg4MFveKt7M4Qbu5uK8WnDxPFJAcqBTo8akFIMKowx3pAgl9VwLsQNJblEg+YCMJzU2iEkMhx6n0AZ+cWrceLwg1XjtG7b07rSoX1iWwOMBKFseHI59QDLwHYFR2EfIg9Jp7XmOhVqZ0HU9jPtADddd94JcJlz/COaKRwzUmr9GMKCz46dhK8it/kXLCa/FXS8mvDQsor5rHGQbV0RgOnbNSwxonD8/hoIlHT3c3oPe5LwVusqwmX5FNfpL29jKwPH95lNzVlDmt/BEXMuL8mNxGPyxB4OhYaMFRvFeflF9Z+oZupkf1x3v2StL00umjGzQqu9oOAIp64ERrlBUD6TNJkwyq5H98EoHlbtV72XdvaTc+n1/YAE6+r2thQLoZ5OudcMRny3VwGl4G1mkgUfP6+LvgoFJRaSpHzzmJGp0JouDCCOb4AN1e/YjVDWm8zb1GfAdBdq4okEWV+QViNwarRiBDpFUAgiQCV1DKuVo7HgUt95XSKL3fGo07m/ZL2ksZfWJxh7ZnjZb6KzBIhOyMKOISbdivSy6Fg5iuPx1m1KbfCwVXGnmxdZQb3B0uyRAYoCM+R6HS5WCiqWbbPU=");

        pvp.setHand(Item.of(Material.IRON_CHESTPLATE));

        NpcServer rankup = handleNpc("rankup", locations.get(4), (player, action) -> new ServerSendRequesterMessage(player.getUniqueId(), "rankup").submit(),
                List.of("§6§lRANKUP", "§e0 jogando."),
                "ewogICJ0aW1lc3RhbXAiIDogMTczNjY4MzY1MTYxMiwKICAicHJvZmlsZUlkIiA6ICJjYzU2NjAzYmZiZjg0OGJmOTM3MzY1N2VjYzUyNGI4NyIsCiAgInByb2ZpbGVOYW1lIiA6ICJpc2FhYWFhYV8iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDQ4ZGM2MTdmYWVjODc1YmM4N2M1MmFhOGQ1ZmVjMWIwYTk3MTBjM2RmZjMzYjM4NDY4ZjFlYjk5YTQzMTQ2YyIKICAgIH0KICB9Cn0=",
                "K/2kXnkUVgh+FfO61U9vLe81Jplwg0TavFhvZ91XvH6FArnPv8FAUFm3EqNodlUkMJgG2GXNLMlndXZHaVHn2aOyODZ1PBOjbaOM8OsNm+4Dkvaw/sSXWlWVpTDPPQ4U5Kiwml4by4STPJEDBAQYM5kfg3pKtA0BgsnqFFcExpUjd4NGvxexIF2QeaumllrvfuEN9lwQpriph6ns/iEmfY0h14JbumEc6ts8LjBgpHsnlpdepLQHFPkJtZ4Qrtcs7FZzyodcQXsbFzpPpb7kyzzhOH3OKzfUm4Wjz7+hjEAisSo7SwIKD1ieYdDP6PQ+m56yKS3kf9ZME+OaDq03VQOCN1iMR+Smzk2DN0yM2JEBW2pArKL6mZs0tZ//m0LWT9vm3JxdCnUjHkVlbVwMmdqo+1gkF9ITn/nkdP6LcWV5rTHEdH9nm1svQF2lDwwOkMTklXQeLE6A8hg/SBjV4Rc279OZe4dwHbBB2ohgnrWaJn7Fi5zkjwMVjrvNuXHd6VhrMfEej7xs/lkJbfyyo8h05efgYIgoJWGlLzqhSVdnY2ldSPW5Ba6tEnUPb6Qu/fPH9kzAsFpRnPIwMv6dRo8wfQAQeiymixgowvg/qWZeBT9qn7adNg43cOLebhAdedhbn/cTz7tXPYiOVZztYwRIrcw0/7iPgx7aO4pHVr8=");

        rankup.setHand(Item.of(Material.DIAMOND_PICKAXE));
    }

    @Override
    public void chat(Player player, String message) {
        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        Medal medal = account.getMedal();

        Engine.getProfileController().listUnblocked(account).forEach(target -> {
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
