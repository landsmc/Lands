package net.server.lands.hub.architect.type.practice;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.server.HologramServer;
import net.server.lands.engine.bukkit.api.npc.list.server.NpcServer;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.api.tag.TagHandler;
import net.server.lands.engine.bukkit.service.menu.arcade.type.practice.PracticeMenu;
import net.server.lands.engine.bukkit.service.menu.profile.ProfileMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.arcade.stats.ArcadeStats;
import net.server.lands.engine.profile.member.objects.arcade.stats.normal.stat.ArcadeNormalStat;
import net.server.lands.engine.profile.member.type.practice.PracticeMember;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.hub.architect.Architect;
import net.server.lands.hub.architect.type.practice.menu.PracticeModeMenu;
import net.server.lands.hub.architect.type.practice.menu.PracticeOthersMenu;
import net.server.lands.hub.menu.collectible.CollectibleMenu;
import net.server.lands.hub.menu.navigation.room.RoomSelectorMenu;
import net.server.lands.hub.user.User;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.util.Arrays;
import java.util.List;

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

        sidebar.addRow("id", "§7" + DateUtil.getCurrentDate() + " §8" + getId());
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
                .interact(event -> new PracticeModeMenu(event.getPlayer(), null).build()));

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
        List<Location> list = getLocationsByKey("npc_stats", "npc_others", "npc_pearl",
                "npc_bedsumo", "npc_simulator", "npc_fireball", "npc_thebridge", "npc_uhc",
                "npc_sumo", "npc_boxing", "npc_chamber", "npc_bedfight", "npc_soup");

        if (list.isEmpty()) return;

        handleStatsNpc(list.get(0));

        handleOther(list.get(1));

        handleArcadeNpc(ArcadeType.PRACTICE_PEARL_FIGHT_1V1, list.get(2),
                "ewogICJ0aW1lc3RhbXAiIDogMTU5NTA4ODY2ODA2MiwKICAicHJvZmlsZUlkIiA6ICIyZGM3N2FlNzk0NjM0ODAyOTQyODBjODQyMjc0YjU2NyIsCiAgInByb2ZpbGVOYW1lIiA6ICJzYWR5MDYxMCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9mNTA1MzJjYTBhNjM2YjEzNmZlMGFhNTkzYmI4NmU4ZDY3YWE3NmVlZjdhYzEzMTU3MzM4Y2IwMmU0ZmM0MDJmIgogICAgfQogIH0KfQ==",
                "SLznN3bkCkxxaBZoE71yqpluagqlNUSg7X83E/rq5WGxYB1R2NUrGw83ZqmPNO7tK4gCl2fymTCejdKWXShm85NtEfrp8rU5xA8ISGjcj42qlEQvjIWSBrdD7vKqz7EZXWexGgOzgK8fVzbnVw8QGh5F8JT32PDu/bqXTtPL3czyKMseZDkjKRljFhplVUpjgXVdYItOQwDEUfzWluSnaQQLNpyQ3bnwNDUF9yZLzWRJ9oeo0TGwlhzxIXJQW20OxPOO/ISKNemxupcG7/Y1BRQ6Zoj3WVm4kp1+e9euabcfdE6EvxYdn5I7s3eCcRwOwSdne5yK2PrEr+lgP0akrsuqB12HybCNl1z/zfk1tLixlOqUyfd07tg3D9gm3T1kCmkSNE9FuSPY/jK3Hq0O4tH91mwn7HA35T/n62UmCQy6+kCc2Q8fS1N/MhzUCYqSU24B66qiKvr3nxKH6Sd3zz7Pbc6IhWW6Pjea3XDpgpaGyYbYT2W/M5nSvECYWwNKA3wlSFOzZu1OOc+IVJx+fTFHlsKhjiYCWtPgwO2ArPZtW/wwPv4JOdR6tUQf6RPnGK+iE1hzripuoZM9PprRFEba4/Gg6upZ3hDWkJHFS275aOxxff1I1RO4EQE1L+mPhjcnu0Zfx8J6uRIN4XcxfwsuP6CIfG/wxSVR/m/OYGc=");

        handleArcadeNpc(ArcadeType.PRACTICE_BED_SUMO_1V1, list.get(3),
                "ewogICJ0aW1lc3RhbXAiIDogMTYzMDU5OTU5OTUzOCwKICAicHJvZmlsZUlkIiA6ICJjNmE2N2QwMmY4MGM0MjhmODYyNmQ5MjhlOTNjN2FjNyIsCiAgInByb2ZpbGVOYW1lIiA6ICJHaW92YW5uaVdpamF5YSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS8zNmYwZDcxYjRjZGYyMDJlNTk0MjA1YjA3ZjlmZGI4ZDkxN2I1YmMzZDNmYzA4NDk4ZWI5ZDExZWVjZWY3YTY1IgogICAgfQogIH0KfQ==",
                "Ax/qlcTpIUmQUsqx9/8cDo+5eHVKZHTh4uET2E7gOH6BqhIo9GuC8PFoHedwbiq3QgttX/xDNb7xP8i9g09urWRzmdt2G7f/ku85yjevG1t2sRanumsT/75xmFArgHukCkDwujfuaKfFfixb/R14NoCdiyq431oOTjZcRj/86lG7aQOSakoaMxZrYowCnDBD6EqxRXrExxeTEDf99YJoeW/wbAi3faRiu5V9e5d/Slv5jxrsqgU2opJ4AvH4JrADFGfjq6f8YQ4Hrc3GSlCbEFpXQo+mvKWzysxtm7gf4edbIE3L/+6qSg4I2Dh2XyyrPy7pX56rHVFu3ovTHscZn1ORq711L5KtbpNSWrLpUvS6cf0+0Ttaf/1vKP5MykPi5L2+SQRKfyqfEyN+VQ4S2uPR0PHBQXawQfNbxh6XZXDdMbKnnxYFZPH0N03umPY0BkztUlPy3KrglyoWA7w6pOgljn5rxFMnhDNULf/6bo+Lb+FBv3Q9+s34+kOxQLiQ4OxZYBjqYek63Emj+YeFZP6REz8jO2fLnaDdIth0l1DvFPDRMBSGH8jJERXmJNGY9V8EtSvbsNMoxDMwwvVM4waBGDnKbZId0LJdb1WTLOY5efC/xhmjViSVhOydlJKS56e0a+Yj2ne+vqyLoPQtH2dnsUU/Ot3rvDvr3AKa8T0=");

        handleArcadeNpc(ArcadeType.PRACTICE_SIMULATOR_1V1, list.get(4),
                "ewogICJ0aW1lc3RhbXAiIDogMTYxNjI1NzQwOTc0NCwKICAicHJvZmlsZUlkIiA6ICIwYTQ3NDJjOWQ3YWY0NmM4OTllODNlNTdiYWE0MTNmYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJDZWxsYml0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzM4ZDEzMWQ5YmQ2ZjJhNTIwY2EyMTJjYWY1MDU0MGJhZGE5MWUyNzA0YmM1YmFhNmIzYzRkNjM3OTE4MWM1NjQiCiAgICB9CiAgfQp9",
                "KYZjIcuwb9IyzklUOihlDBB9VlHleijlQoU/hAVfeVeOW1EKV1EsNC/KOTIH4K6h5LbLrPO3sIuSDYSteMtgnMQ8dgFWqy0uzPAaz3oQ4PCpOYmO6rJ3d3LEUow8j9qObYsgOXGEla++L+Gb9Wnr/KUZJdf8sWsQR++QMQ7IPUHkT9rdjEqvtzfho0qcl2+gyWLcTx+HfVrsRk1R6xqcpYIsuF9vPvEPKuNaVFaUmA+o78c94md5mSKyM7TrBquAhJBmty/yC5klWXMHb0n//b9bYcVkrJvw7oU9wR4g3y4mX5frU76uCA/AX90Uksu7V8En5thQkm+n7T73jhY9Yrt0jp3Zi5mnY3Tch/HzTxIjStMJCsHdRolHhogoOGzmXV05TwB5+mOqxcWHZtOexy3t5oiQua9olK8UoUTRb3XBIkAMZSXG+TvAnTtSEhsLNQVe8+KICGqhgObrHS4/hpHDmUlTcOkmCiYeGtJLL9INrfOrW9SJsLSKvJWXnFCRayr0Yz7I+Jb+3KLwUt7Zzn7845V3epSyQmR48dDOhqrzUi3D8U6Xx+rZb2gyd8GhMRVOVqdQRCb8fPGuJR2TFQSAg3sGHKdyrKw2inXvkM+KNUAJSXATbwIXvwvlyo9seiKwS1cP5LgsNtSfftmJaN5Pp98orJKyFeFHAD95ZNY=");

        handleArcadeNpc(ArcadeType.PRACTICE_FIREBALL_1V1, list.get(5),
                "ewogICJ0aW1lc3RhbXAiIDogMTcyMjA3NjQ2NjEzMCwKICAicHJvZmlsZUlkIiA6ICIzMzE5Y2ZkMTdiMDU0MTEzOTdiYTI4ZjlhMmJjMTg1NCIsCiAgInByb2ZpbGVOYW1lIiA6ICJQYW5zaG9GZWlrIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JlYWFkOTAyM2E2ZjU0MmVhMjA5YjA2MDk4ZGQ3OTBhMDZmY2YxOTdkN2QyYTVlMTc1NmRkNDFhMmU4MmQ5NzMiCiAgICB9CiAgfQp9",
                "Qtw837D7klEiHw1rxNor+G+C1UDKCFcwn1naFrCoQ9E4xNzc2q1QKKdlvOOtur6T0BOP2cV4dxGF3hXk2KAQb3of4vYvcD3EVhDWFT3FnDYzNq5yl0c9IfwHnh1fB4XuGIJyBDCqYWcxQX51Ng5CKhJfaTz2G7UaJp+ZIZfCSJ3jY9CeSvtkayWZoeHRA6TeQ9dz2gBlGEn+Ku68Z8cAZR1tUZ+X4fAsVyUTRn5Zd1Hqi/GLXYsNHBAUDZv2xcmgrO0D3h18J7eA1zRuXHYyIQ3OSg6AhVBvHBvGBbcFk242ecoOOsL8xhEMwwmvvK/ehm0EltJDg8SwBlb5NIgpATfr9rUXVGRT8BstNzCt2H2F/URMR6LrbaY1sHhCQFYtKROSSB41l5rm3Nsq7iLMf1Z8SFbg3rxd04/9jEBcNQ3zcyD4r0VCEsXcHnrNGASc411nR3BSgm9JWoLaNr8oh7XukatlMTkB+E3EGfEw57P6uXcZWIgPzEx407WS0R2HTSvbnL+j9XfsObq10+UzELW9i1dPP4A8R2PkgJXhPCmMgs69iT/UiVFPOlt0WwZrCq6bDi9JKkz+tFHu8gDoG4verXuKzvi0xhx6Z49vL4wKz+k0do8vOA/Th6znDnAQBgqYDGK7Ki0d99AtFz6eNn1abX2HIorPBwDFJwh6fyk=");

        handleArcadeNpc(ArcadeType.PRACTICE_THE_BRIDGE_1V1, list.get(6),
                "ewogICJ0aW1lc3RhbXAiIDogMTYyOTc0MTc3ODEzMSwKICAicHJvZmlsZUlkIiA6ICJjNjc3MGJjZWMzZjE0ODA3ODc4MTU0NWRhMGFmMDI1NCIsCiAgInByb2ZpbGVOYW1lIiA6ICJDVUNGTDE2IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzEzZDlmNzQ0MDBmYWM3ZGNlZmJkN2UzZmIwOGJiYmEwYTAyOWFjNTI5MWQ2ZGRiZjJmZGM2NmM5Zjc3M2QwOTMiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "bM2F1UUTW2ID6a0VZr2hFC28RZr+cM02JbpIX1wWP2sNP5G/1asOVS/D5RGcRFF2JPgQHPWlkMsh2C26U8UGoQUHoq3qWku6eO4S+ZJeiUMfnHPvxzcdXXEt5NaPexMURghmgrJlw7DRlXgUxUGXQ8G4j8LOkHHD5L6f998DOibUbZacyHklJkC8hA/OizdRsQ+aR+g7RDH8pSQx+mYO+T4OUBHSBOEVSKT9zozEGglTNUCJVtR01/sIYm0d5gQIj+yu/wBhsTVQ1pUSkV22DEhGLHPQJOO5+c0xU1gkhBst3k3dZhWqNAaSUQYVFQhTbZ0I59qs7fQbUNuUP05rlLPKYhLj7oewSOgt7XsdATwdrMP3ZPF/ldJmbCXKGYEY/kmZhV2jTm6bnALN6QbG92vEK2pdvvi9J0Q/1kuIRJuqzmS8LOhTDAK+eVv81MTC8VVZ33uWqaz8Y8PbBFZjxN4/oGEtZcA/XB+Qg1TCO5p74rs/dkx5PACe3qEgyPRM0N/BH6BtbFhiAd0WF5005X9J8TrT9WU2WVX65oF3eAB15t78+VgeX5o1THu+QkbaHZFKL4oQbK7h+KoaLrxSFk4Zy7QhOy5joQG6tttrETrXcwDh4+ZfPS/+Etd89CrygS9eUHhUbzcabbkXbq8jgOb0X7dAu01dkynfnOO6rJg=");

        handleArcadeNpc(ArcadeType.PRACTICE_UHC_1V1, list.get(7),
                "ewogICJ0aW1lc3RhbXAiIDogMTYxNjk0NjkxMDkyMSwKICAicHJvZmlsZUlkIiA6ICIyNzc1MmQ2ZTUyYmM0MzVjYmNhOWQ5NzY1MjQ2YWNhNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJkZW1pbWVkIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzU2NmE4NzQ2MDE3M2FkZjA2N2NiMzU2YWUyMDBkMDMwNTA0Mzc4YzU1MmUzNDI4YjQ3NzRjNGMxMWE1OTljMjQiCiAgICB9CiAgfQp9",
                "L+ohbl85Yw0QGCSeAntiV+1G6Uh+fYP6/Uxa1n9HI/dG1sIuJUto1iQNxXDuxn3maclmXBHH26Ebp1jaKj5JVXiPrTN1qfsFZcePiUCY0PaaEbi2/FRZ710grMusSg3VP1aeKIXTSlPJrxMejx60MfzfSfbTfDaz441yMmWqKFrLqs0MQbhAgg3iK268dLioLq1dAMVNTzGbYph1wrrXLxN179vEARMtXh3ExCUGB8OOoGbIH9paDPhAiKLcJU/Nos/l/SfnimpspS3LGb/lYyvfLzVMZG7isnD8+U/tjC9DEwTdGOruA4+1Fg4kPGu3TzRb/sv5xw1xDBTBBym4BnfWx31PgGO6e+UbcR6+AsgZ9viceb9WErazd1ed/vQZCABZCdymLAR19cqVsBKMwh0ycZ2c8OGFjuQGENJkukthsvlMnFWMCXaHg0fbXYrQqIAIHm5Na4H0GeJT/kNF2ay3TKVG9QLgzCDBzt1guBTImDUYtYUrpNCZzSwV73NXZLV5HhpY42Qi/dos1oAktyRa06s7uTMQDfYZe/gVGB1EdCUwA4v0RsLf/Plq24RHUYB7CFd1aJ59C8SftjKXIKqQLj2KTcbHzni7YvjYA0RlLYAZfRT6gDZBYk3Er21r/d8TLzZ3OFjEe+j35VCbQPv0tLT8nIGUtR2pyMQzqfA=");

        handleArcadeNpc(ArcadeType.PRACTICE_SUMO_1V1, list.get(8),
                "ewogICJ0aW1lc3RhbXAiIDogMTYwMDI5MDQ4NTkzOSwKICAicHJvZmlsZUlkIiA6ICIwNjEzY2I1Y2QxYjg0M2JjYjI4OTk1NWU4N2QzMGEyYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJicmVhZGxvYWZzcyIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9iN2U3YTQ2NGQzOGQyNGJjYWY5MDMwM2RhZDdkOGQ5YTQ1NTJlN2E4ZDJhOWQyOGU0M2U0Y2I4NGZiOWQ1M2MxIgogICAgfQogIH0KfQ==",
                "cBQP562nqVttcD97H1sFI081pP6vKlU0w8cKh2g8+1JAaqOU62F5dJMGx49qMvWPx5o8+EplCQWboR+J6Xe6rwFLakb1o1DHaW7N6vMDssr0e9bIHI8LXhsHG07GdiksxcGCpwFKpezZYsMYyGLoGuspGRfehOrGgThGhHrwJlZdLl/o0gqTqUXrEvq+Ys3bycutf1qQFnKox8urGX2MipAPA68G8Nwy6RAAq4lEp6vcyTbN06kbvdowqFv1FLxjcXKuCA3DWmFn6Ypcd7ea0h4oVPxuZlVg5hxE0rzv1DjJ9M+ZRBJtT7nTiJ1FhDXxf1vsFM5YL66wrQg9UOBfObvG4tTcvMeJ8gSzOWdFxZ+RUmGqJQuTDsIxzXsNGbV9BlRR1LCM5LaG9WP15SGAOi7nDCImhIlj4CLw45cyfmYd93hTq2P1FffpApBylyr9mJF5kMWtTNr5Bb5ad8bNtHGwtiLyzdGnS26FkclWijCGG25TlsAdCj+cSDwj8jJz/qeHq5CFpJYobrob9FaXmdBf2r5kxJ3Q0dmH2VU2B9aIytiYBG5eAw2SyokqVP0KMDWyNi6lmeEOrtKjC7PbFEjRdTNFEiy5FTbcUMtkbODApY4jQeCCdWsrKyX2opfYpRTfCJ7/T5D/pvX3eJZcu4nF9nQZcXNr49CHSA6VkBs=");

        handleArcadeNpc(ArcadeType.PRACTICE_BOXING_1V1, list.get(9),
                "ewogICJ0aW1lc3RhbXAiIDogMTY3NTM3NzAxMTg4NCwKICAicHJvZmlsZUlkIiA6ICJlZmUzNjNkN2MyNGE0Mzc5OTQzYmVjOGY3NTE5MmY2NiIsCiAgInByb2ZpbGVOYW1lIiA6ICJ4ZmxhciIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS83YjhhYWJiMWNlZjI4YWQzZGRmYTgxNTI2YWY5Nzg0NDBlZDBhMjdkYmQ1NjI0YjA3ZjM1YmExOWNiZmIxNjAyIgogICAgfQogIH0KfQ==",
                "dTlmG4S1bowhdjaUA5wSoCSMAYKu1bIBXSqu6naWUjwB6LY/gur+jxhcI3UWK7O+LqAeNhXOjDOwOewdJq3nt5wYutxCsfpgpT65RwHC8zIH169L2K/7kHyk8vyY0pfG/1BAwI4s6C2rim8EtkA89EFmwYhRTh59hqw1NRUrowrQb9Xn7vAckP60KEesS89/pt8WBtoRnX/2i3fHIBoNDlyLtoFViAZh5huT6cau98v189KQWNEPbz3L9rCnMgm5qfMJs3bMENtsWFSnho/At1Iloh30oIb0u7w1P9aXfnuQwka4XTL5v2GRjvXxvIrhLl+NODrZIXB4LoBiMkqnnY8NNiSOO3SmdT4vBgZrcTfhfTaIjtCphk/107Snk0UYfb7lvjkBtnj7Y+udDRmOfyXXDSn4UPeKnsViC+DuLTZQWT+B64s1g1WKcoBxJR0VFWRHgcCZ2cv+nASGGkDUI4ZMYVPjq0/P0Rh8tPar3nd0oZDM94Aaq1ZcVMEOvz81IZ3cwkTRzULXgjz2SIR1ZxOloiWC24TmPDylcwc9utkBL2TYEz+ggVnzDe3uBcXI3U+XM2V+0d86dfWR/1MXDfiv2Q+OSzW2YjmkhGYt7QEMA+w/DSidiPhiObD5/rjNxcLfAr8LP41iXuNRplt+jrvguDHPU/j9UyBuXIgurxA=");

        handleArcadeNpc(ArcadeType.PRACTICE_CHAMBER_1V1, list.get(10),
                "ewogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJpZCIgOiAiM2MwYTI3ZjI3YWE4NDFmODk5YmU3NjBjMjhkYTkzMWMiLAogICAgICAidHlwZSIgOiAiU0tJTiIsCiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWIxOTQwMGJiODk2MjkwNjRmYzQ1NzM2MWE2MGZjZDA4NzY1NDdhMTBlMDRmYjJkMjQ5Y2ZhYjU2N2NkNmFkNCIsCiAgICAgICJwcm9maWxlSWQiIDogImQ2MGYzNDczNmExMjQ3YTI5YjgyY2M3MTViMDA0OGRiIiwKICAgICAgInRleHR1cmVJZCIgOiAiNWIxOTQwMGJiODk2MjkwNjRmYzQ1NzM2MWE2MGZjZDA4NzY1NDdhMTBlMDRmYjJkMjQ5Y2ZhYjU2N2NkNmFkNCIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfSwKICAic2tpbiIgOiB7CiAgICAiaWQiIDogIjNjMGEyN2YyN2FhODQxZjg5OWJlNzYwYzI4ZGE5MzFjIiwKICAgICJ0eXBlIiA6ICJTS0lOIiwKICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWIxOTQwMGJiODk2MjkwNjRmYzQ1NzM2MWE2MGZjZDA4NzY1NDdhMTBlMDRmYjJkMjQ5Y2ZhYjU2N2NkNmFkNCIsCiAgICAicHJvZmlsZUlkIiA6ICJkNjBmMzQ3MzZhMTI0N2EyOWI4MmNjNzE1YjAwNDhkYiIsCiAgICAidGV4dHVyZUlkIiA6ICI1YjE5NDAwYmI4OTYyOTA2NGZjNDU3MzYxYTYwZmNkMDg3NjU0N2ExMGUwNGZiMmQyNDljZmFiNTY3Y2Q2YWQ0IiwKICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgIH0KICB9LAogICJjYXBlIiA6IG51bGwKfQ==",
                "bdvDyFs8RuVw4g2dwNg4v+f0rO1FATAkfyUYO5e8GVH+kI7A6ianzFk7HmP83T5qG2RvFKIwSpy7QRUnYuBh3ZVhdfMIDYAYgmG3OE0UijILFKaXjCXoHLJ8dx0V8FXpHYfX7gWoFqraKrhXbFoVi43e0R5NwQc3YFzT6HdS4XqkxWYsvWi6R4SrY5dwfDw+HRaVmuwnavwZXSRAC5Xh2Siz3NwEja0pc7wt0eoH05P7zXySYkrCPqO1A7wAXJw8YYxuFZiBir10fFvsZIx57txyu9QQ8ZWWrFVf37PyVNz3BQ0SBAjjeJ+tqWuSTgaq7RTFKvIWIfhqYc5iihEDEMOrclU+GEUjsi2inYi3gSC7x2ww115cOpXfjVvx416UsdNTsXD6AvynY0D6ABWp+hZnWjK3G6f7pSl7x6WRZGO5HbOCTUjstfI95o+/n7E8cXstCtVRtyr9ssLOWvAqeFmfKpfKxKFfILARqVkk0Fcm3FEvaY67CU5pNNpkMHjxGS6yGY/6rd3QH2UQseJflBp3Qw/AkF/aGy7K6MCuWtkaYDjvSvuAZ4VWJ+kpRRBUSQZUyJ39MVPfid7+5Ek9Td6MX7Y1JhrV0xsQ1OfeaZRBMi2JM5kaNR86rv8Jyg+9l4D4x5c6uSPSh7PkbaDNPurOzwooWcoeV3KHeNm0SMU=");

        handleArcadeNpc(ArcadeType.PRACTICE_BED_FIGHT_1V1, list.get(11),
                "ewogICJ0aW1lc3RhbXAiIDogMTcxMjg0NDg4OTEwOSwKICAicHJvZmlsZUlkIiA6ICI4YjA2ZmU5ZGNjNjg0NDNmYWNmM2QzODA0NWNkNTMyNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJDYXN0aWVsY3ZyIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzU3OWViNDgwOTUzMGZiMTZmZDU2OWI4MTNlZTg5NmRhM2QzNjllYzllNDRhMjkyMzFiOWIxYTE5YWZlZjM4NzEiCiAgICB9CiAgfQp9",
                "cNveAW4j0zcWQqMcKaK0npvTjyv8j8c+bZNetGB+why98tnsvzcta3+O2bkjotddolKcJtyK+UjJlS0l0+p6N3MsqrDrzxmhcY9deeXXsCrbVlCd+qStXHjN3Mw4tRhs01LlxqN5jg2UHfu4IJF9sjNLGI5WqAjd5DTvrUserl2Y8w0BImdIjdFNxiYdn+F6qLMtpQm2Kal9sFOfrNZKCBMxsdAabdL+r9Xm2mTnPgs3eUEanAoKeEyoq0uAlwmI1IcOnO4ZIGlaBEE/fSZBg6N07NZ06ZIS1EeSBF7F2U91ogJZAVwx9PdDBjdVn1WF4XKzc6PxuUdZZvBWCzae99uXfQncgMUSMRY+amUluIv6d9y5IuZB9BqPJ37RivzHX3+42zLl0JG8+Lnz6cC5XYgu26OcC1ICvqRvgiwyLfyO8IXcpU+Hr7Q5qWrVON/5ZuFgwOARfB6jZeNSn2d7/9CK8gjl4tal2Bc2nVLLDu5/cebvfcJe5IUN8tQmWg2aE3QcdOJxKDoa5UNe33LnEAeWvnWaTeZ12QiKeSu9rhGAg6uQL1IpXWSvPsFcJTwd2oSATNIF90M8OK2oICBhuUG64I821ApSI+SBsYx3tFKUaRFZGdKBFClu0jOPvIdwZlyCEeZXVGFpo9U5b8nhWw9DGl8X8RN9sGlSdCp7RnU=");

        handleArcadeNpc(ArcadeType.PRACTICE_SOUP_1V1, list.get(12),
                "eyJ0aW1lc3RhbXAiOjE1ODY2MDkyMDU4MjcsInByb2ZpbGVJZCI6ImIwZDRiMjhiYzFkNzQ4ODlhZjBlODY2MWNlZTk2YWFiIiwicHJvZmlsZU5hbWUiOiJNaW5lU2tpbl9vcmciLCJzaWduYXR1cmVSZXF1aXJlZCI6dHJ1ZSwidGV4dHVyZXMiOnsiU0tJTiI6eyJ1cmwiOiJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzdlMDZjZmMzZDQzZGIxMmRhMmRiYjYwMjkzZjA0ODIxNDk0YjAwMjdiMjc3MTU0NzNmMWMxNGRiZjUzMGU4YTkifX19",
                "QcwpXqAjlurqUHnm+QKs2aGmW/Fb7gcSQFCA8KrtENUp4E5ftBhDhHaAZAxIMb53KElRc/4kSpL2C8FB139EOOnv1kLIOumz/HDFYfThZp4KxzU03ffAaZ58c4q4ja1T4ackVHqAurWvneGjgGpkpy1QDG+rCwD28g1vloppjd1OYpgIQ7Er6NO3psDuQRrWR4Ywdi1ZqC1ipQbvQgK/R8GWpX7yBmDbrPfh3PKgyPvT/aQBh1klmGcfPb6GZCFpInYZJSvW0izFop+mlpBIXnUs6K7M8mzuQRlcC8FQrgrXrSJW4co9anHpT5xBoC3NbWv2O0iV1qmVQrFHVbzOJvEZTYT1lc3G1TnXl63cLUvebgKfWMlRphQe9efqvKRHVnz+xYorINOefs7cVVao7ysn/6fy7mtKOIgi6eoOUPX7A7lUg5w3hMGggww3qNQSDn3HE9klF967pAovuSvAc8IU/xEEsbvB9KgB19QAPRLdzWXPiC1oQlpNzymlJGhLANjT3tyKGa1Y14kmuZza3d4v07ZMX7gj33jHbdLUhspCng4e5E1aK0SLIXAyh38KwkIUsowljh9vzkgJ8OU85q4OuMYBBh2pegnXoD9qRn3DcihCqvfEawsJ8WGh3fhDkrhe2RyLJZLOAcOAPOjgF1QMlv/J/RKjdi4DQP+gRs8=");
    }

    protected void handleOther(Location location) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location,
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MjEwNjY3OTk0NSwKICAicHJvZmlsZUlkIiA6ICI5NjFlZjYzYTE0ZDQ0ZjdhODM1ZGFiMTRlMmFmNmUwOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJ1UGlwZSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS83OWM0YTZkYTI5NmRiZjIwNTA0N2M3ZmQ4YzVlNDllYjRmZmMzOWExZjMwM2U0ZTkxNDQwYmIxOWJlZWE2ZWI4IgogICAgfQogIH0KfQ==",
                "cIdxi8zTbv4JfKdaqTA4UALzChCqrFdI/044LWzLf4PB3HK1R2BI7wAyzrSySyrNFqdNcF6FUIMvxGE0rzFKSl65zVxI7Lv31HvRSF/N4NGpQW9cPRva0BewwBiVgno+fkX1g6yGGCq1S8iwBqFofREHF6Ens8cZm4fPn9QvahQuvryzXSk89hSRYYXD1JL/tIT1gUFlB9iFNaHcxH3nGa0ZCnryzisMZuCqUfFjGs4E1S80/SClguaXW1D6Opf1Ap45UVTOJ0VvHlfGstLu1coH3jov4R2V5qIIhTRMd/UrHiBX1JYrhZNH2bSmgktNsKXpYbme2PnX8djF21uWckzZKdCpZnGZl0nC/rpx+d+FjVz1yLnhJvA5T4YrRzNxwvdpqOpgPRbrVSIJG6Nd/0xglLhZpY4JRBfWN0WaFO/nXsiKGF3ddl4gapzCPpmt9dAigFqORO1ZGhrT6CvHvG5/ZJWP3CoWE4UdOg6o2StRs9JNUW+iqQgsMfom4ajznhff1O349ErszT4kDRHGPqTEKXlcqisxgNHstcaW+8jmYz6w6h+HboY5gzzdwZGGGxfoMLqvcf8/5l9PBLUQ8pT2BE6T6QqGnXLzAjhudj5SsAEe/RfLOXEcaK22PMgsKRntwiVNc4YuB2GdjmVwo/Z2fHkowRIFyuvBQ/Ng2z4=");

        npc.setTouch((player, action) -> new PracticeOthersMenu(player).build());

        npc.setContact(true);
        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer("other_practice", location);

        hologram.setText(Arrays.asList(
                "§6§lOUTROS MODOS",
                "§eClique para ver mais."
        ));
    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(1.2).setY(0.5);
    }
}
