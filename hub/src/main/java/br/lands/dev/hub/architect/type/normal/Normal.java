package br.lands.dev.hub.architect.type.normal;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.hub.user.User;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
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
        List<Location> locations = getLocationsByKey("npc_bw", "npc_aquatic", "npc_practice", "npc_pvp", "npc_manoel", "discord_head");

        if (locations.isEmpty()) return;

        // Manoel
        handleManoelNpc(locations.get(4));

        // Discord Hologram
        HologramServer discord = BukkitEngine.getManager().getHologram().spawnServer("discord_head", locations.get(5));

        discord.setText(List.of("§9gg/" + Constant.SERVER_NAME.toLowerCase() + "mc"));

        discord.setTouch((player, type) -> player.sendMessage("§eEntre em nosso §6Discord §bhttps://" + Constant.SERVER_DISCORD));

        handleServerNpc(ServerType.HUB_BEDWARS, locations.get(0),
                "ewogICJ0aW1lc3RhbXAiIDogMTY0MTk0MTE3NDQwOCwKICAicHJvZmlsZUlkIiA6ICJiNjM2OWQ0MzMwNTU0NGIzOWE5OTBhODYyNWY5MmEwNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJCb2JpbmhvXyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8yOTY5ZWUwNTY5YTI2MzRiZDE2Mjc5YjVhODRkY2VkZDIxNjkzNDc3NTNkZjMwNDUwZmFhMjRiNTQ0N2UyMGUiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "U0jmE7cZnaUZwFDlQmChWHUkUX6VtQGjxPDD41paZ3tme8haWEQvYoJhWHeNLnW5uThQ5GVyPDv/dOqGLDaBjFe2MVPKjEMWCNtY/xj9Ntqj0U0EezJCE7LsNGpzba6m6oIbvMeEcoHifKB02fTd+P1QwEP7kri+4FcF9x7XqABjQMfRqpLiSUYwxUvC9higlOA1FQT5vFw4fgWcCrDkalsSTsoMiD+MsKWbTQPlMwbEvi697ML4XIh32RNBcOMDmOl3wId5/sIOEMz7pWhi7v0Ck5ljP7sdzW0rH2iRHFJq+9ecqwzo4vG8Y1nqYAXHU0JrUQOLje/D3KOw7ZHkH6ADafwlU86doDRA3fh3Z5nmJrFf8obDPjMMrvvuXowiZCMOb8IjNbE/F9UvuRNXE+jX2PJmrG6eH1nX4nzAr0PRDYMKYN65D+oOdkFncNYl9R280+UIoibr067AddDY65vXU2V5mYp2DH1bYzcZK4Me1rUytAZ8vKeOUccdHsBnumlL0w7sS5IkHsLK38y0PB7T8ocqr/yt9iISqP92O1TFRxIuySlcHMwkFCcRuDDs1Aa8dw7ckXv/pEFH/fzsz7OuHIXncLmVNoLO+9RAvN4ZpvFh2tf/6eRZ4EBMHDQX/iStcqtcwl39YNEmoLy9n0nbAJxZLnX02Sr/Q6aoz3c=");

        handleServerNpc(ServerType.HUB_AQUATIC, locations.get(1),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MjY1NTE1NzAzOSwKICAicHJvZmlsZUlkIiA6ICI0OWIzODUyNDdhMWY0NTM3YjBmN2MwZTFmMTVjMTc2NCIsCiAgInByb2ZpbGVOYW1lIiA6ICJiY2QyMDMzYzYzZWM0YmY4IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzg5NmZmZWFhNjcyMmU5ZDMxMDZmZDdkYThiMTE2YWM1NWI4NjU4NjRkNTNlMmZiOTQ1NjZiZTQzMjllYzBmZGYiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "xUKqcyoh9IcrZStWWdt7MeKGN4HQ3FtT2BHLO0POZvzo169GVxJr3Y9jfsItOJ174ExhC8GvqfJR3rfO2mr0EpRiR13fxchPgyH8iR7v8tZq9M2kezZgHr7y22A3RMwV/C4+eC/wQwiB1P7GqgTbzBZ4Da/esfo0yzyYLpwaF9Z358CdRz0/LqcKw1ZcEgZA7ROBtwNS5TngalaDFif7D6SmQFmV0aIlMl2TVXw1XM4JwhWV58fcwoF/PnCpJqyutjXMC9Mk1Bu967sJ84tUWYGvhvYsA+RxkN9dMOxR2Y6rf7Eoq/wxHvEuF9muRdPNo7sBWsl5A2kHLuwDBrOZCzQmHiU46Cq+ePzX2Ag68Y57wmQZFMZSCQsNxY7cfEtR4dVc7J0bULr7Ik1qSv3KpHinwsS/Cr1E9uPg8PKigwNOdgIRWVuXZu6GyXmcWpZ1g3lIYQ8YyfU1W7umac7Sc82PKkAPg+QvJro4pyGL1/s07Je3oawdAnXWQ4W2SGzsWm2UHdfEUg5a/C+CGd8x4Re/krr/bmQJq74Ha14GQMBuBQLZ051TTCImbmgDT1/9bK9aP+SDfh2MqmmjOttMQt0qNLSbrjuyrfZbYeu6WJ5tJ3JZntTiaAReUbwcwZPOif5a9fZ7zMwjGQNrhNAOHAJwny3tvEJngn1QLfsknG8=");

        handleServerNpc(ServerType.HUB_PRACTICE, locations.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0NTY1ODgxMTk2NywKICAicHJvZmlsZUlkIiA6ICIzYWE3NzRlYjRiNmY0MzlkODA1NDJiNWIzYjFmNzY5ZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGVSb3NlUXVlZW4xOTIiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTRkZjYwYTE0NDY5ZjY5ZDU0ZWRjODQyZmI3M2EyNzhlMzZjOGU0ODQxZTc3OTM1Y2U4OWZjMTI3NjMzZTk0NSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
                "xiGc4c7Ux9eZ4kF5SwNZ3d2Lt8BERFiWqjSp1ZNs46yYJPCadBBukPL20NslPIIxzuHXBDM5QHMb2ircLd2DP+zec6hO66Pc8t0X0Vou00r15znoDGOk37bfGkFkL0IWCFlvn7E0rWDde5o7qY529VCTcHjmxx1rh3bPEe9C/QGDQI3kq1R60hAfRgD3ktScy+wGIdmvIAdBoeM5TwRc8+/XWz8Uy4sRFI4V8zQCMGGVRVcR5Gyvy/P3rNZwI5Z14lL23Y6kLzednk9gK8Bqbd5bihRKMxZaGeWXBSGVm0e419i7c5+k2fTpY/bIzQF4gRQ4se/ViCwzo0MxJjjweC3YpFWBvvzaY8m+KW0oxhp1tcc2fHfrLGj/IL8CzAHtFL+FR5jxL6sQynLTnh0zWyLSCMnQZ03IpGcQ+AyjEmSoouglqwLTZSfnJtibptGCa3xRk+X1o9h/OKI1bzpnqkl/9drLp0v09j+Mgqc1wP11xxUvl02kL1GYamn/h3od/YhWeThG3L1VcXaCmHvW8dNsr1KgN977xxEClX1Xd6Qij//t0Td7U7u25DT/i67uv56k+s//a83ckfMtJgYeqxXsPcyRPXIoNg18oyoji5ZGbDcTLtaAUa1vyAfiUMJu/3OLtrjsAGv1m5Bn/jRzKXFKYuSHMeitfSciaG8I8Rk=");

        handleServerNpc(ServerType.HUB_PVP, locations.get(3),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MDI1MjUzMjY3MywKICAicHJvZmlsZUlkIiA6ICI1OTgyOWY1ZGY3MmM0ZmFlOTBmOGVhYmM0MjFjMzJkYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJQZXBwZXJEcmlua2VyIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzI4ODg3ZjkzMDNlZmEyNTgxMDg3Y2Q5NmM3ZTcyMzM2OTBmNzYzMjBlZjY2YjJjYjE3NzIzZTk4NGRkZmYzM2MiCiAgICB9CiAgfQp9",
                "Uq3Vm7FAFvcLTmBnr87pFGzJsn7PHaRp5Ne+3gTspCnQNVQQFF0IGrZoxKrhl9kcH9ycM3r5fS1PDG0x/J0V37Ebzbu4Kp+nKCoeLM+kPYf2imIuu5SlbGt4OWniT5W/66+6DdMYK+i02qGPZVDfuDJ4eK/Rr/psFDxRqF5DcX1Mg1QksSxNEoUZNygB9NM8+6jm+L5dKsNzZI4yCHMrn8VhAKsAFcJ0jqmmyZ9I8qjFFfulvruB6UEV7nmgvuvT4ZsBkVFoc49HfqAkg2Yhy8ueQhdepadTLo0NA68x4GgtiO3LKuLrdtawKgL7B+7brpGej0nlOqqs9F+m1+52futoT96czN+ZyZXdm+Q1PmOmTjUnNXqDc+BbeNiRPZDJCqN0oXWIoaJS8FuK8NcMlusJOgb4Bpbua1Q33k92jl1m010ONq1/3S62hrBo0tKLY1AK41GHFqZkP3qDm7t+avH2pSZP8quFmgQpcZAeknPkdy7CZSYiMKwlouoU5tba2Hcu4RMBM4PTN0ybJJFhpi3kd5UsVVuga20mnl08SZPW2Ge1F862mVRhc9ODJsSFyCN+7FeXgcsjoIqDHJRU02twfE4OsZU5S3g6ZBUgC3Q6YjWuwv8av789QmZfr/7DD+/XHrPspyxo+vVX12ryKs0XtY4eMlY3jlHfig18viY=");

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
