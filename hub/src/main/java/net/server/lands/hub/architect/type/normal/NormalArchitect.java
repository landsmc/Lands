package net.server.lands.hub.architect.type.normal;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.user.User;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class NormalArchitect extends Architect {

    public NormalArchitect() {
        super(ServerType.HUB);
    }

    @Override
    public void handleSidebar(User user) {
        Profile profile = user.getProfile();

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle(Constant.SERVER_TITLE);
        sidebar.blankRow();

        sidebar.addRow("rank", "Rank: " + profile.getGroup().getColoredName());
        sidebar.blankRow();

        sidebar.addRow("lobby_id", "Sala: §7#" + Engine.getServerId());
        sidebar.addRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(profile);
    }

    @Override
    public void handleEntities() {
        List<Location> locations = getLocationsByKey("npc_bw", "npc_aquatic", "npc_practice", "npc_pvp");

        if (locations.isEmpty()) return;

        handleServerNpc(ServerType.HUB_BEDWARS, locations.get(0),
                "ewogICJ0aW1lc3RhbXAiIDogMTYxNDE5NDQ0ODIzNiwKICAicHJvZmlsZUlkIiA6ICJiNWRkZTVmODJlYjM0OTkzYmMwN2Q0MGFiNWY2ODYyMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJsdXhlbWFuIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzE2ZjdiZTcxNTFhZjFlY2ZjY2I5ZmU0YjNiYjI3NDIyM2FkMjhjNDU3ZTM0OWY2YWJkZmE4MDkxNDAwNjA2ZmUiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "RwLKVCV46AczgaMsIc/2yrLXGoKQdp/k1ESvfl4Ri92UpP04jatqY6KiNGIDbJjFCJmoU1h0Bj127iHEpGHb1mwf3h/+/7hSLiKN0CABi8J9aMDsFcsIwA4YaP0jsdlflHx7vzZmOA87aIN75rVRaVA4qWCe7mHevqHpVcIz3R3p1Uh+A2CAZ7SkSE8+HACUUek4R3T4magGYIlH0g3mlw96/BWCVbkViXxVJYoSmovwX0BYHfIRtjZILc2OPB+I3bpCOQ+WB7YbF8KloD4eyFJYC7dg+n/X9oCDXSKPD6yofQlvavvoyH1QSEtmidJQYDrJWR4KtslpTKCaJibQ3ywV969tpanYxl0QXfTleIVYaALwHkRZ11DUY78laOJP+q/PJ9/XGAaYL01J/e2DBUbaHxlqsn0vYka0H8T9MJ5YcCGFv6q6p1QFRY7gCTifcsZ+vfMmTHAitPAabBSuOcA1FLwBQIzJTYjsnT1etY+TYTPmJxOC3f1dqwjMttF9H6pIsBBUdWIzpsmdh1xw/iemBRYjwtWoIR9v2SG4QruHgqHKIPBZnmk1aG5ymmIjD4NNH8EqXPF8cg3US8IbM7jbQ+8AO+TgrryZYSEwJqDNW6x7eTMVWM3WcHXnEoAjJ6B2ScHGB0glQDpE4yhn1TxDwY+DiL1Hgx4U04JXX0I=");

        handleServerNpc(ServerType.HUB_AQUATIC, locations.get(1),
                "ewogICJ0aW1lc3RhbXAiIDogMTcyNjM3NzQ5NDc2OSwKICAicHJvZmlsZUlkIiA6ICJjMTJkMmY5ZWJhZGI0ZTllYTIxZmM2M2M3YWY3M2E5NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJEcmVhbXlOZW9uIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2RkNTU0OWYzNTczYWM2ZTRjYWQ0MDdjNTRhZWZjMjZkOTAwOTMzZmQ3MmQ5NGIxOTA4NTkyMzg5YTM0Yzg1MzEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "WCKPDLGRBjI6Mf0OlbDAjwbaxKlEiG9tZSGc5sVvYFfBlTsEYU6Ehdu9wbeNUX6h2T6Y/v8f98r5GSKuLhNTsSM2M2Ldx5NiGkmZrIWQKCE4fAUR24ozfojFStSuRlnpH0oz2FGzzNI9Tw39EXKBViEK79RqB83dhu/FIWq912AcGL4Y0mddC/HWPKbqsK5vfbur2C4/7FX/WNFmsMY6bOPT0o1+2BSJlDlDpGYffWFT7iUV8K9kJ6Alz4XPN0Cu5BMgQ7s94xa8JbxQ1BO4u77fANVKjXDRUwlp3GSuoS+InzicQeLselIq/Gw80L6YdkiHV5IWjaLVs3egMGK8Qdpp+H9Y6xqtyOknJfV71meshgc6nqGHb30ctqQOdaFZc5HNFGf08pKhcY4ZLZdv2CSzQ5kqNzv7CMh+iySrD1LCEk8xQvWQtgtS8vJ7uGTsrLsHbHCGnqF8N1IFyp8HJxgWxX4zuUj8bsHShtMK5mcXRolS39TbuL1ni8kWGOMajGHXlYsZNphgb6EDxGIt4gZhnrPOXVsnJ+Uu0JuynZ/Ak50qctealEEXFJVQZ6XLHVZzlqBjaToGfk7yHCYlQXYwrtQ6Ew/yHDM9JGoeZvqSMuAD96qd3NKXeMAQmcjH4PkpK8wzOsahrYOSeh6wnVJsoYiKpJQKqIyfFcY/tXg=");

        handleServerNpc(ServerType.HUB_PRACTICE, locations.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTczODA5NzMyOTU3MywKICAicHJvZmlsZUlkIiA6ICJiYTllNWY4YTc0Yzg0MzQ5YjY3ZTg2MzBlMDRmMTI2ZiIsCiAgInByb2ZpbGVOYW1lIiA6ICJhbW9ndXNwYWRvdyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mYTlkNTZiNzQ1ZWZhNDM5NTM3NDE2MTU2YzJhMDM1ZjVmNjhlMmE5ODE1MTlkZWI1MzVhMGU0ZjY1MDQ2ZjkwIgogICAgfQogIH0KfQ==",
                "l5Kp/qhAJFZN25lPNeeu/k0WFswDFgRxVlQxsSP6UfPJ92HHPoe3C7cxWoP/3e5ZBKLS+vNpN47cQhY/xULTyzKzsvROpaxou3/vTCsFNadQgy6gQekv+8xWSCBGHKTBv7Ns6mtFZF6EdwaUAvBRN/r2Ci84rLKprBZjgKss5Tgf4WVvz5QPpaIQTeWSpaf8ec7iQMNkT8tUb1w7qnr/L/vOJLj0CUWK4vLabh65rXxEDepgDEeh/3pmw0YpjOinegG1eUYeJlGSPf7x67YglIpumbPckzljH7YHLqmPP4Q/yIiHnV6dqfVJ0dveiapuxi6toQoJtNTzdSzErMzPEEZF2Efg2TCKTaAavKDP7u+yD2P/T/G2XoP7nspTMOpPQIXp7wFll9CG0jhUtyylEBkscUqQ+tl0Udj769PjvYk+3928K+nUiXdKjCXwrvXWgsomjQbvaLf+KQKN763xhhxGaw0sT7gCnsmkYdz97UlXQohztoWwNxOA7pMqaVGMlACcu9stFElh1FnR1zhnG3eKkjgIwjKwSscgTTk+XjNVa8yvFegDQ4uoE30Mtu8AndgTgj+r5tGhlGT2TqpCDohRmj2n7os0FZ6DgrWzS/WIAe1weBpp+VPL7EBTSDYEMcfyThvq9aJ85mbTLDWXtjVXXUS76F36ORy2ovwp72E=");

        handleServerNpc(ServerType.HUB_PVP, locations.get(3),
                "ewogICJ0aW1lc3RhbXAiIDogMTY4MzQ4NTY0MTUwOCwKICAicHJvZmlsZUlkIiA6ICIwYTQ3NDJjOWQ3YWY0NmM4OTllODNlNTdiYWE0MTNmYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJDZWxsYml0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzdhYjgxNTQ5N2UwN2RlNjFmZGY3ZGIwNDAwOWQyZDE2MjliMTcyMWM3MzU4ZmJhNTI4YTRiMDA5YTA1OTljZDkiCiAgICB9CiAgfQp9",
                "a8P0skdRz6qb2xpFtzYt7eZi8/HseRhi0XJLLcPmwXI/NNnfjcFqGnZAL4ahXvO/Fni5E1vo0W4eQl3qS2hxsD26ZkECHKaxMHA5/fmtDxzkO58p/VrG26ndFPGeGDZQDNkRh7I7ri5GPRnoH+PNbdiiueBD572BlONO4iU0gdM2XjG4oVIWTwnv0D+Q4SDuMM4ihTDLuBnaLhECNLnza+/Bh/h4zR6qSCTvwEZI8guJe5cSEeMuaI1G1jgeCEY3wQhfcfjvuqQMGHYUHkcrepkS6CJmOzFbwot3xfLyGdRA3gwMP/fMUZmXkv7VAgCLevYqmJ5d/Nl6V5t+nC7iuI06A63riOdhC5xv60mDNrkBVAcBXbIWgOWfD4g7+9yr0Vrpq3nRdSwC5Dfi+6ssCEZarAk0vsKtHIumdYW/lpvSUrxUenb9Pw/UVJpIs2Nsam4WgS7vq1UQeQiFVXIhCfhaRJ5do98OE/tvyHAD8+PT64qV6W/rsn//5sZJhBnaEkK9CaPLLnA6ALdG1a7zyOy5g0Pqq2/OQUl049tVAf4bte05znsLgFK8DMs6c0HbpVz3L4gzTFzmrOeXq+6e2KpdUCwoXhgITCXAobB0j1KfjP+kd9ttExFhxzRKSeS44IZTl/4oX5pn1eW9GTmeN6QxvnQ4jvqcm675bai5EKo=");

    }

    @Override
    public void chat(Player player, String message) {
        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        Medal medal = profile.getMedal();

        Engine.getProfileController().list().forEach(target -> {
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
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(2.1).setY(0.6);
    }
}
