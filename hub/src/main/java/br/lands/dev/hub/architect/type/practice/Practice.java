package br.lands.dev.hub.architect.type.practice;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.level.LevelApi;
import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.event.list.update.type.UpdateType;
import br.lands.dev.engine.bukkit.event.list.update.type.list.AsyncUpdateEvent;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.bukkit.menu.account.AccountMenu;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.member.type.practice.PracticeMember;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.architect.Architect;
import br.lands.dev.hub.architect.type.practice.collectible.PracticeCollectible;
import br.lands.dev.hub.architect.type.practice.leaderboard.LevelLeaderboard;
import br.lands.dev.hub.architect.type.practice.menu.PracticeModeMenu;
import br.lands.dev.hub.menu.collectible.CollectibleMenu;
import br.lands.dev.hub.user.User;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.concurrent.CompletableFuture;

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

            if (hand != null && hand.getType().equals(Material.BLAZE_ROD))
                new PracticeModeMenu(player, target).build();
        }
    }

    @EventHandler
    public void onUpdateGame(AsyncUpdateEvent event) {
        if (event.isType(UpdateType.SECOND)) {

            for (UserModel user : User.getList()) {

                if (user == null) continue;

                Sidebar sidebar = user.getSidebar();

                if (sidebar != null)
                    sidebar.updateRow("in_game", "Em jogo: §e" + Engine.getServerData().getOnlinePlayers(ServerType.PRACTICE));
            }
        }
    }

    @Override
    public void join(Player player) {
        PracticeMember member = Engine.getPracticeData().of(player.getUniqueId());

        if (member == null)
            member = Engine.getPracticeData().save(new PracticeMember(player.getUniqueId()));

        Engine.getMemberController().save(member);

        handleLeaderboards(player);

        super.join(player);
    }

    protected void handleLeaderboards(Player player) {
        User user = (User) User.of(player.getUniqueId());
        if (user == null) return;

        Location levelLeaderboardLocation = getLocation(user.getHost().getWorld(), "leaderboard_level");

        if (levelLeaderboardLocation != null)
            CompletableFuture.runAsync(() -> new LevelLeaderboard(player, levelLeaderboardLocation).handle());

    }

    @Override
    public void quit(Player player) {
        super.quit(player);

        Engine.getPracticeData().startExpiration(player.getUniqueId());
        Engine.getMemberController().remove(player.getUniqueId(), PracticeMember.class);
    }

    @Override
    public void handleSidebar(User user) {
        Account account = user.getAccount();

        PracticeMember member = user.getMember(PracticeMember.class);

        Sidebar sidebar = user.getSidebar();

        sidebar.clear();
        sidebar.setTitle("§b§lDUELS");
        sidebar.blankRow();

        sidebar.addRow("rank", "Rank: " + account.getGroup().getColoredName());
        sidebar.blankRow();

        sidebar.addRow("level", "Seu nível: " + LevelApi.getDefaultLevelColor(member.getInfoLevel()));
        sidebar.addRow("progress", "Progresso: §7" + Util.percentage(member.getInfoLevelXp(), member.getMinXpLevel()) + "%");

        sidebar.blankRow();
        sidebar.addRow("players", "Jogadores: §a" + Engine.getServerData().getOnlinePlayers());
        sidebar.addRow("in_game", "Em jogo: §e" + Engine.getServerData().getOnlinePlayers(ServerType.PRACTICE));

        sidebar.blankRow();
        sidebar.addWebsiteRow();

        sidebar.display();
        TagHandler.updateTag(account);
    }

    @Override
    public void handleHotbar(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        PlayerInventory inv = player.getInventory();

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        inv.setItem(0, Item.of(Material.COMPASS, "§aSelecionar modo")
                .interact(event -> new PracticeModeMenu(event.getPlayer(), null).build()));

        inv.setItem(1, Item.of(Material.SKULL_ITEM, 3, "§aMeus dados")
                .skullByBase64(account.getSkin().getValue())
                .interact(event -> new AccountMenu(event.getPlayer()).build()));

        inv.setItem(2, Item.of(Material.BLAZE_ROD, "§aDesafiar jogador"));

        inv.setItem(4, Item.of(Material.CHEST, "§aColecionáveis")
                .interact(event -> new CollectibleMenu(event.getPlayer()).build()));

        PracticeCollectible random = PracticeCollectible.random();

        inv.setItem(5, random.getItem());

        inv.setItem(7, Item.of(Material.INK_SACK, user.isVisiblePlayers() ? 10 : 8,
                "§fJogadores: " + (user.isVisiblePlayers() ? "§aVisíveis" : "§cInvisíveis")));

        inv.setItem(8, Item.of(Material.NAME_TAG, "§aCriar evento")
                .interact(event -> {
                }));

        player.updateInventory();
    }

    @Override
    public void chat(Player player, String message) {
        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        PracticeMember member = user.getMember(PracticeMember.class);

        Medal medal = account.getMedal();

        Engine.getAccountController().listUnblocked(account).forEach(target -> {
            String builder = (!medal.isNone() ? medal.getColoredSymbol() + " " : "")
                             + (!member.isLevelToShow(ArcadeType.NONE) ? member.getLevelId() + " " : "")
                             + account.getTag().getByPrefix(target.getTagPrefix()) + account.getNickname() + ": "
                             + (account.isAllowColoredChat() ? "§f" + Util.color(message) : "§7" + message);

            target.send(builder);
        });
    }

    @Override
    public void handleEntities(User user) {
        List<Location> list = getLocationsByKey(user.getHost().getWorld(), "npc_stats", "npc_manoel", "npc_practice", "npc_train");

        if (list.isEmpty()) return;

        handleStatsNpc(user.getPlayer(), list.get(0));
        handleManoelNpc(user.getPlayer(), list.get(1));

        handleNpc(user.getPlayer(), "Practice", list.get(2), (player, action) -> new PracticeModeMenu(player, null).build(),
                List.of(
                        "§6§lPRACTICE",
                        "§eClique para jogar."
                ),
                "ewogICJ0aW1lc3RhbXAiIDogMTc0MDUwODE2OTg2MSwKICAicHJvZmlsZUlkIiA6ICJlNzdlMDRhNmMyMzg0MGVmODZlOGViOWY4NGQ3OWVjNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJMT1JJU0pUMTYiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjQ1YmJmNzMzNGVhZjg4ZTRiNDgwNmUxN2QwZjM0MjU5MWEzZjU5YjVjNWU3NGIyMzgzODE1ZTRlNjg3NWRhZiIKICAgIH0KICB9Cn0=",
                "H6R6FZytIbpf34AXTXeGsFJJny0EzR6+6U8SzPG3QxIreMHUF+2B896gF4eClh0ncyegAwLrFSmTOtPVtbbi2dbpP/8PTULimGObpgL/SxNtLpnKEzRnaSXc+1RQvk75OQju5Wg6RyhyIEwbS6l3ZNUBxL3CqJbWHYpZNWmsDBZN276gQy+gMxW8wg12gwQA5T0Z/ui9HxajDd0am3wlDtLpZ29P0MGAwArsHfzF4kbsVrUbPO9bKTW6EeZ+F3TTH/W0e/xqBAPAemac3e+njNiHOp/Hg+ad0091WX7CR0VhZiBsb56u07nTdv8/YrAfXIRk0cv0p8RBnO6rk/tGITh9NeOsB7i5WIAgge+8kV6h3HgoPvXCUlDpCSzieIjJRxcyqqtnoAD5Ug7eQqQaDOBI4eXaVqtxwVOMsJo9072tGDTCp/VFBBWcITv0OGIwaBKDUUGSvKWiDJhPy9F+REv4hdSXSRYYXlZP0TF4UMHLKc/FuHd37mvA/V5mYT9t3Go6WwAGZx4BYvvpHrva04yaiwpZkRURozatCxF0l4S9ta8Hi1EfjR+jVW7jCg6L4+zvM37Ntu4rjeQgVKu+AOZ2gSfVyc/wqMQqMXxbOdKIsAGerIB6eYxsqyCi6ip5TJf0MycCwfqoVrc2ZQATcm3cOnaNuJ7O4BHrJIAVNAY=");

        handleNpc(user.getPlayer(), "Practice", list.get(3), (player, action) -> player.sendMessage("§cO modo de treino está indisponível no momento."),
                List.of(
                        "§6§lTREINO",
                        "§eClique para jogar."
                ),
                "ewogICJ0aW1lc3RhbXAiIDogMTYxNTQ3ODk4NDQ2MywKICAicHJvZmlsZUlkIiA6ICJiN2ZkYmU2N2NkMDA0NjgzYjlmYTllM2UxNzczODI1NCIsCiAgInByb2ZpbGVOYW1lIiA6ICJDVUNGTDE0IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2JhN2E0MWRjYTJkYjU2OTE3YWYzNzI3MmE5ODZmMzk2ZTVmMzgyODZmZTM3MjU4YmY0YmU1Nzc1MmYyYzIwMGUiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
                "u1VEi7h3qovE4joClJVsSe+b+32VnQVGsLPToOQ0Nm+5KzMI8GSucmsxEX/QdBRMkV6WBXa0/wP/kIpFZuNK2vBkhA6yIZXB6CkiOGMdSeyOCmGE3EI5ukEb8CJgCQgcGTOWleJvxUElQ4LoH1EYHcdbBz3LlVgQ74XRfQLWLN0qEvo1QhNFMOQDGnFFznCkwMapT1a74AxIAtJTRQ/kckBTtA+8llK60I01HG44iXHTcpMkNQX8zKG39c/Mf1wlY5atBybZD0z3x/z8qSaEWV9cuE7igOKs1xawvJo5rURhdW1/w86IQAkZ267C+G1Y3ZV4Br0UOEiZYV4WsT7IC+jc9CfrbOqq4Alt8hM+HsYrsDRmvZ+KF+GuVCeLLHWjNvNSZrpJgc2pogk1xod2PLtOYWQHsxUuh7IbDSiDpGYyn33/cloPJxmD5Yno8U7tgoO2rrPkH8YPqmmW60FKRe6NHeTH8i4I7z4OB9IkL9RTwidnFZRbm30ZNKIwZ1B4e9Hkz34uWMtgDXtBR3EZN7cT2lXgr16Sum0qofhIxJKKSGXzlYJG72YVLPeFEW7pFhL5zwE8iWz7vaWNl3MjBZjW9CjRYztygmFPTindzKkswS5+SFjd1GYyXuGGq/Tfn2hIRd6mrE1UCGN5Ioq+hkAdngbLCPB56MlSkYwqDrY=");
    }

    @Override
    public Vector getSlimeJump(Vector direction) {
        return direction.multiply(1.6).setY(0.7);
    }
}
