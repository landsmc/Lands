package net.server.lands.hub.architect.type.normal;

import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.BukkitEngine;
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
import org.bukkit.event.player.AsyncPlayerChatEvent;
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

        sidebar.addRow("id", "Sala: §7#" + Engine.getServerId());
        sidebar.addRow("players", "Players: §a" + Engine.getServerData().getOnlinePlayers());

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(profile);
    }

    @Override
    public void handleEntities() {
        List<Location> locations = getLocationsByKey("npc_bw", "npc_aquatic", "npc_practice", "npc_pvp",
                "npc_manoel", "discord_head");

        if (locations.isEmpty()) return;

        // Manoel
        handleManoelNpc(locations.get(4));

        // Discord Hologram
        BukkitEngine.getManager().getHologram().spawnServer(locations.get(5),
                "§9" + Constant.SERVER_DISCORD);

        handleServerNpc(ServerType.HUB_BEDWARS, locations.get(0),
                "ewogICJ0aW1lc3RhbXAiIDogMTYxNDE5NDQ0ODIzNiwKICAicHJvZmlsZUlkIiA6ICJiNWRkZTVmODJlYjM0OTkzYmMwN2Q0MGFiNWY2ODYyMyIsCiAgInByb2ZpbGVOYW1lIiA6ICJsdXhlbWFuIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzE2ZjdiZTcxNTFhZjFlY2ZjY2I5ZmU0YjNiYjI3NDIyM2FkMjhjNDU3ZTM0OWY2YWJkZmE4MDkxNDAwNjA2ZmUiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "RwLKVCV46AczgaMsIc/2yrLXGoKQdp/k1ESvfl4Ri92UpP04jatqY6KiNGIDbJjFCJmoU1h0Bj127iHEpGHb1mwf3h/+/7hSLiKN0CABi8J9aMDsFcsIwA4YaP0jsdlflHx7vzZmOA87aIN75rVRaVA4qWCe7mHevqHpVcIz3R3p1Uh+A2CAZ7SkSE8+HACUUek4R3T4magGYIlH0g3mlw96/BWCVbkViXxVJYoSmovwX0BYHfIRtjZILc2OPB+I3bpCOQ+WB7YbF8KloD4eyFJYC7dg+n/X9oCDXSKPD6yofQlvavvoyH1QSEtmidJQYDrJWR4KtslpTKCaJibQ3ywV969tpanYxl0QXfTleIVYaALwHkRZ11DUY78laOJP+q/PJ9/XGAaYL01J/e2DBUbaHxlqsn0vYka0H8T9MJ5YcCGFv6q6p1QFRY7gCTifcsZ+vfMmTHAitPAabBSuOcA1FLwBQIzJTYjsnT1etY+TYTPmJxOC3f1dqwjMttF9H6pIsBBUdWIzpsmdh1xw/iemBRYjwtWoIR9v2SG4QruHgqHKIPBZnmk1aG5ymmIjD4NNH8EqXPF8cg3US8IbM7jbQ+8AO+TgrryZYSEwJqDNW6x7eTMVWM3WcHXnEoAjJ6B2ScHGB0glQDpE4yhn1TxDwY+DiL1Hgx4U04JXX0I=");

        handleServerNpc(ServerType.HUB_AQUATIC, locations.get(1),
                "ewogICJ0aW1lc3RhbXAiIDogMTcyNjM3NzQ5NDc2OSwKICAicHJvZmlsZUlkIiA6ICJjMTJkMmY5ZWJhZGI0ZTllYTIxZmM2M2M3YWY3M2E5NSIsCiAgInByb2ZpbGVOYW1lIiA6ICJEcmVhbXlOZW9uIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2RkNTU0OWYzNTczYWM2ZTRjYWQ0MDdjNTRhZWZjMjZkOTAwOTMzZmQ3MmQ5NGIxOTA4NTkyMzg5YTM0Yzg1MzEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "WCKPDLGRBjI6Mf0OlbDAjwbaxKlEiG9tZSGc5sVvYFfBlTsEYU6Ehdu9wbeNUX6h2T6Y/v8f98r5GSKuLhNTsSM2M2Ldx5NiGkmZrIWQKCE4fAUR24ozfojFStSuRlnpH0oz2FGzzNI9Tw39EXKBViEK79RqB83dhu/FIWq912AcGL4Y0mddC/HWPKbqsK5vfbur2C4/7FX/WNFmsMY6bOPT0o1+2BSJlDlDpGYffWFT7iUV8K9kJ6Alz4XPN0Cu5BMgQ7s94xa8JbxQ1BO4u77fANVKjXDRUwlp3GSuoS+InzicQeLselIq/Gw80L6YdkiHV5IWjaLVs3egMGK8Qdpp+H9Y6xqtyOknJfV71meshgc6nqGHb30ctqQOdaFZc5HNFGf08pKhcY4ZLZdv2CSzQ5kqNzv7CMh+iySrD1LCEk8xQvWQtgtS8vJ7uGTsrLsHbHCGnqF8N1IFyp8HJxgWxX4zuUj8bsHShtMK5mcXRolS39TbuL1ni8kWGOMajGHXlYsZNphgb6EDxGIt4gZhnrPOXVsnJ+Uu0JuynZ/Ak50qctealEEXFJVQZ6XLHVZzlqBjaToGfk7yHCYlQXYwrtQ6Ew/yHDM9JGoeZvqSMuAD96qd3NKXeMAQmcjH4PkpK8wzOsahrYOSeh6wnVJsoYiKpJQKqIyfFcY/tXg=");

        handleServerNpc(ServerType.HUB_PRACTICE, locations.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTYyMzA0MzQ1NjU0MiwKICAicHJvZmlsZUlkIiA6ICI3NzI3ZDM1NjY5Zjk0MTUxODAyM2Q2MmM2ODE3NTkxOCIsCiAgInByb2ZpbGVOYW1lIiA6ICJsaWJyYXJ5ZnJlYWsiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGM2ZmZiOTU4MjI2ZTk3N2I5MTUyNDkwYjY0MzdhYTEyZDU0OWFmYWJmODIzNmU2MjUzNWZkMzU3OWE2OGVjMCIKICAgIH0KICB9Cn0=",
                "InZRMGaAi9n2ROLN6PA037pZoHvPbC9K73m4mgGYwfRwm5zsT/+haGdfC88BQ0Mz86jH5jDYO+QbcdM4ZIKqhykUDn4qNj7B9kcDA5TbPGJH44UMLYB6sJnxeLx7nGXroXIrEAbsiCoNeLsLupqtSgK9/sWPtDhNdykeXawmeX1hS3zsmZrz+Qepe3X2PwMI9eNGglOcskPAORuwEGt86ORQq58pGasFrYiA2fHTuTv4T8gztZxQY1wjgCEOz8QFwjC/jmAiWk2flUyvhbDxxsJ6fyQmODnf9ZN90ad7cwXRkDVaZO8ThrRZmU1dhSyag5JCrnrrzA6oXutuzEWCznnM4z0Vc6/dtAu6QLPoy8WtFUTeG8fIkduZR5yWfvcLw6g0c5KbZ1RSbqgWqyABS077wpVbymMSOMoeVfgyA7xANCAywoQBsQNxILUqDQ+zjog3n8p+nzIZyaCYKbvuXdBH6IdAWBpCiENg3lQcu9RkC0qicG7FOXRFxwsZofsooIJbkQIqfiTZtU2AB/50j0ehZ7BVEvowiGLzLZonu8B6usCOskzcAMfgOzrSoU1vCfIVPR/ED357t+Wu2rSABUmPx8s3X9W1glR2fuV5dFYjkfQC+C1pdeuvd1gorHRBr5XZUmwOQIpEj/x/encoNb0uvBJM4AYsTqNPd7lf3zw=");

        handleServerNpc(ServerType.HUB_PVP, locations.get(3),
                "ewogICJ0aW1lc3RhbXAiIDogMTczNTM0NDA5MTg5MCwKICAicHJvZmlsZUlkIiA6ICJiODU0NWMxMDlhZjE0ZGRjYmY4ZjhmZjg4ZTU2NzI4OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJQdGFrb3B5c2tDWiIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS84MmRhNGY1NDgxODE5MjcxMGE3OGFjNDVlNjI3Y2ExNmJlZjg4MDQzYzhiMTNhOTU4NjM2ODU1NGMwOGEwZTA2IgogICAgfQogIH0KfQ==",
                "Eu8c+SC9BCYH5qDpU/aALFEqRXeXa3nifZkCZAAL9K9XZ6yM++mZm4jWBNojyRxMWM32mRoFEJRY7rOvOtMwkUmIEm7XCdVhkEK36cPQ1aT0wLksYbeHpFok70Om6fOiFVXo3jxcAk13pd1xfpNjp4d0YfiqUehqW5/6nSXa3/ZqlMgNKuF8ZenXZ2UV8dSq6SY2x/xmGQGKbXWyygI9MLviXF5Hq7nCSQBn6dXGDpTu/HqTW+Mg53T4H8ogi6aGq76WXhquR09bkR/uHsEzyVA40yB3Q6gh9qPegTUCC+1W+xsiqXqzcTw/P/fGzs4nPWetM57a6tu+y4aedqkTI8TFy42YCV1AOIk3nvUT+4w2LAy0iAzlj1bhdQdnRiffHhpl6WD6iKm1LRolK/XpH6a03Dcq+Uay7b6Z4Hg5Vf8Yi3fsGlu5jpyH3nI4ylF9Aj33thOguNG0XQKIYL0xyvgO7IwPLmy0qMfPlEmklNp8JfJbTF52/UCmOGabDa/kDDX+B+aOzmYeel/xjdSwa3GjoziUllMTgxTucoH7QneX8Nqj/uVxxZdjKIITTZMblo6gnQ73HzufIOcc2FgHOr3elzTAXZJydPser4FH7VF8Lb57hfPYTkK/9eNHQi9KQ81b0yjXVgdGzkQIQEDm8UW+h3rh7kEOu09BlpNhVkQ=");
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

            TextComponent messageComponent = new TextComponent(profile.isAllowColoredChat() ? "§f" + Util.color(message) : "§7" + message);
            text.addExtra(messageComponent);

            target.send(text);
        });
    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(2.1).setY(0.6);
    }
}
