package net.server.lands.arcade.game.arena.context.state;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.arcade.BedWars;
import net.server.lands.arcade.game.Arcade;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.game.arena.context.objects.event.Event;
import net.server.lands.arcade.game.arena.context.objects.top.Top;
import net.server.lands.arcade.game.arena.context.objects.top.user.TopUser;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.area.Cuboid;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.slime.SlimeWorldApi;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.vanish.VanishHandler;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.bukkit.util.player.PlayerUtil;
import net.server.lands.engine.bukkit.util.title.TitleAnimation;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.elo.Elo;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.StringUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static net.server.lands.engine.util.list.StringUtil.StringHelper.makeCenteredMessage;

public class ArenaStateProvider {

    public static void execute(Arena arena, RoomState phase) {
        List<User> users = arena.getAllUsers()
                .stream().filter(user -> !VanishHandler.has(user.getPlayer()))
                .toList();

        Arcade arcade = arena.getArcade();

        switch (phase) {
            case WAITING -> {
                arena.setTime(0);

                users.forEach(arcade::handleSidebar);
            }
            case STARTING -> {
                arena.setTime(30);

                users.forEach(arcade::handleSidebar);
            }
            case PLAYING -> {
                arena.setTime(0);
                arena.setFullTime(0);

                arena.getData().setEvent(new Event());
                arena.spawnGenerators();

                /* Atualizar dados dos jogadores */
                users.forEach(user -> {
                    Player player = user.getPlayer();

                    if (!user.hasTeam()) {
                        arena.getTeamList().stream()
                                .filter(Objects::nonNull)
                                .filter(team -> !team.isFull())
                                .findFirst()
                                .ifPresent(team -> {
                                    team.getMembers().add(player.getUniqueId());

                                    user.setTeam(team);
                                });
                    }

                    Team team = user.getTeam();

                    Location base = team.getSpawn();

                    if (base != null)
                        player.teleport(base);

                    Tag tag = Tag.getColored(team.getColor());

                    if (tag != null)
                        user.setTag(tag.getBuilder());

                    user.setMatches();

                    arcade.load(user);

                    arena.handleEntities(user);

                    user.getProfile().setArcadeRoute(arena, team.getCodeId(), user.getState());

                    BukkitEngine.getManager().getHologram().removeClients(player);
                });

                arena.getAllUsers().stream().filter(UserModel::isVanish).forEach(user -> {
                    Player player = user.getPlayer();

                    user.setState(PlayerState.DIED);

                    arcade.handleSidebar(user);

                    Engine.getExecutor().runTask(() -> arcade.handleHotbar(user), 5L);

                    arena.getPlayers().stream().filter(search -> !search.equals(player)).findFirst().ifPresent(player::teleport);
                });

                handleDestroyColiseum(arena);

                // Remover times mortos
                Engine.getExecutor().runTask(() -> {
                    for (Team team : arena.getTeamList()) {
                        if (team.getAliveUsers().isEmpty())
                            team.destructBed();
                    }

                    arena.getAllUsers().forEach(arena::updateSidebarTeams);
                }, 5L);

                // Tocar um trovão nas ilhas
                if (arena.isType(RoomType.RANKED))
                    arena.getTeamList().forEach(team -> {
                        if (!team.isDead()) {
                            Location base = team.getSpawn();

                            if (base != null)
                                base.getWorld().strikeLightningEffect(base);
                        }
                    });

                if (arena.isType(RoomType.RANKED))
                    arena.send(
                            "§a§m--------------------------------",
                            StringUtil.StringHelper.makeCenteredMessage("§5§lRANKED BED WARS"),
                            "",
                            StringUtil.StringHelper.makeCenteredMessage("§eAlguns §6itens§e estão inativos."),
                            StringUtil.StringHelper.makeCenteredMessage("§eVença e suba seu §6rank."),
                            StringUtil.StringHelper.makeCenteredMessage("§eMas §ccuidado§e! Na derrota, você perde §bXP§e."),
                            "",
                            "§a§m--------------------------------"
                    );
                else
                    arena.send("",
                            "§4§lIMPORTANTE",
                            " §4§l* §cA aliança entre times é proibida e resultará em punição.",
                            "");

                arena.sound(Sound.NOTE_PLING);

                arena.getPlayers().forEach(arena::hideAndShow);

                List<Player> playedPlayers = arena.getAliveUsers().stream().map(UserModel::getPlayer).toList();

                PlayerUtil.handleLifeBar(playedPlayers);

                Engine.getLogger().info("[" + arcade.getName() + "/" + arena.getId() + "/" + arena.getMap().getName() + "]" +
                                        " A partida foi iniciada com " + arena.getTotalPlayers() + " jogadores!");

            }
            case ENDING -> {
                arena.setTime(10);

                arcade.updateStatisticalData((Team) arena.getWinner(),
                        arena.getLosers().stream().map(team -> (Team) team).collect(Collectors.toList()));

                users.forEach(user -> {
                    Player player = user.getPlayer();

                    CompletableFuture.runAsync(() -> arcade.load(user));

                    handleEndMessage(user, arena);

                    PlayerUtil.removeLifeBar(player);
                });

                if (arena.hasWinner()) {
                    Team winner = (Team) arena.getWinner();

                    List<TeamPreset> losers = arena.getLosers().stream().map(team -> (TeamPreset) team).collect(Collectors.toList());

                    // Enviar títulos (Vitória / Derrota)
                    sendEndGameTitles(winner, losers, "");

                    // Criar mensagem de vitória
                    String winnerName = winner.getColor()
                                        + (arena.isSlot(Slot.SOLO) ? winner.getPlayers().stream().map(HumanEntity::getName).findFirst().orElse(winner.getName()) : winner.getName());

                    for (Player winnerPlayer : winner.getPlayers()) {
                        if (winnerPlayer == null) continue;

                        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                            if (onlinePlayer == winnerPlayer || winner.getPlayers().stream().noneMatch(search -> search.getUniqueId().equals(onlinePlayer.getUniqueId())))
                                continue;

                            winnerPlayer.hidePlayer(onlinePlayer);
                        }
                    }
                }

                arena.sound(Sound.ENDERDRAGON_GROWL, 13, 1);
            }
            case RESET -> {
                users.forEach(user -> {
                    Player player = user.getPlayer();

                    if (player != null)
                        player.performCommand("playagain");
                });

                // Gerar uma cópia nova da sala
                Engine.getExecutor().runTask(() -> {
                    if (arena.getPlayers().isEmpty()) {
                        SlimeWorldApi.unloadWorld(arena.getWorld(), () -> {
                            arcade.getArenas().remove(arena);

                            arcade.copyArena(arena);
                        });
                    }
                }, 25L);
            }
        }
    }

    private static void sendEndGameTitles(TeamPreset winner, List<TeamPreset> losers, String subTitle) {

        if (winner != null)
            winner.getPlayers().stream().filter(Objects::nonNull).forEach(player -> TitleAnimation.sendWinFrame(player, subTitle));

        losers.forEach(loser -> loser.getPlayers().forEach(player -> TitleAnimation.sendDefeatFrame(player, subTitle)));
    }

    protected static void handleDestroyColiseum(Arena arena) {
        Location spawn = arena.getLocation("spawn");

        Objects.requireNonNull(spawn, "O spawn da arena \"" + arena.getId() + "\" não foi encontrado.");

        final World world = spawn.getWorld();
        final boolean originalTileDrops = Boolean.parseBoolean(world.getGameRuleValue("doTileDrops"));

        Bukkit.getScheduler().runTaskAsynchronously(BedWars.getInstance(), () -> {
            // Coleta e filtragem de blocos feita em paralelo
            List<Block> blockList = Cuboid.getBlocksFromCenter(spawn, 35, 55, 10)
                    .stream()
                    .filter(block -> block != null && !block.isEmpty())
                    .distinct()
                    .toList();

            // Destruição feita na thread principal
            Bukkit.getScheduler().runTask(BedWars.getInstance(), () -> {
                destroyBlocksSafely(world, blockList, originalTileDrops);
            });
        });
    }

    private static void destroyBlocksSafely(World world, List<Block> blockList, boolean originalTileDrops) {
        final int blocksPerTick = 100;
        final AtomicInteger blockIndex = new AtomicInteger(0);

        world.setGameRuleValue("doTileDrops", "false");

        new BukkitRunnable() {
            @Override
            public void run() {
                int startIndex = blockIndex.getAndAdd(blocksPerTick);
                if (startIndex >= blockList.size()) {
                    cancel();
                    world.setGameRuleValue("doTileDrops", Boolean.toString(originalTileDrops));
                    return;
                }

                int endIndex = Math.min(startIndex + blocksPerTick, blockList.size());
                for (int i = startIndex; i < endIndex; i++) {
                    Block block = blockList.get(i);

                    block.getWorld().getNearbyEntities(block.getLocation(), 5, 1, 5)
                            .stream().filter(entity -> entity instanceof Item)
                            .forEach(Entity::remove);

                    block.setType(Material.AIR, false);
                }
            }
        }.runTaskTimer(BedWars.getInstance(), 0, 1);
    }

    protected static void handleEndMessage(User user, Arena arena) {
        String separatorBar = "§a--------------------------------------";

        Team winner = (Team) arena.getWinner();

        if (winner == null) return;

        ArcadeType arcade = arena.getArcade().getType();

        List<String> messageList = new ArrayList<>(List.of(
                "",
                separatorBar,
                makeCenteredMessage((arena.isType(RoomType.CASUAL) ? "§b" : "§5") + "§l "
                                    + arcade.getServer().getName().toUpperCase() + " " + arcade.getName().toUpperCase()),
                makeCenteredMessage("§eVencedor: " + winner.getColor() + "Time " + winner.getName()),
                ""
        ));

        // Renderizar tops
        for (Top top : arena.getData().getTops()) {
            if (top == null || top.getUsers().isEmpty()) continue;

            messageList.add(makeCenteredMessage("§b§lTOP " + top.getType().getName().toUpperCase()));

            List<TopUser> topList = top.getTopThird();

            for (TopUser topUser : topList) {
                Profile account = topUser.getAccount();

                if (account == null) continue;

                int index = topList.indexOf(topUser) + 1;

                String tagPrefix = account.getTag().getColor().toString();

                String color = index == 1 ? "§a" : index == 2 ? "§e" : "§c";

                // 1º CassioMartim - 5
                messageList.add(makeCenteredMessage(
                        color + index + "º " + tagPrefix + account.getNickname() + " §7- " + Util.formatNumber(topUser.getValue())
                ));
            }

            messageList.add("");
        }
        messageList.addAll(Arrays.asList(separatorBar, ""));

        Profile account = user.getProfile();

        account.send(messageList);

        /* Mensagens individuais */
        TextComponent playAgainText = new TextComponent("§eDeseja jogar novamente? ");

        TextComponent playAgainButton = new TextComponent("§b§lCLIQUE AQUI");
        playAgainButton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/playagain"));

        playAgainText.addExtra(playAgainButton);
        playAgainText.addExtra("\n");

        account.send(playAgainText);

        winner.getPlayers().forEach(player -> {
            if (player != null)
                TitleAnimation.sendWinFrame(player, "");
        });

        // Estatísticas gerais
        BedMember member = user.getMember();

        if (arena.inTop(user)) {
            int xpForBeingAtTop = Engine.getRandom().ints(120, 250).findFirst().orElse(120);

            if (arena.isType(RoomType.CASUAL))
                member.addInfoLevelXp(xpForBeingAtTop);
            else
                member.addEloXp(xpForBeingAtTop);

            user.setXpGain(xpForBeingAtTop);

            account.send("§b+" + xpForBeingAtTop + " XP");
        }

        account.send("§eVocê reivindicou §b" + Util.formatNumber(user.getXpGain()) + " de XP§e nessa partida!");

        if (arena.isType(RoomType.CASUAL)) {
            String current = member.getLevelId(), next = member.getNextLevelId();

            final int xp = member.getInfoLevelXp(), minXp = member.getMinLevelXp();

            String[] barAndPercentage = buildBarAndPercentage(xp, minXp);

            account.send(current + barAndPercentage[0] + next + barAndPercentage[1]);
        } else {
            Elo current = member.getElo(), next = member.getNextElo();

            if (next == null) return;

            final int xp = member.getEloXp(), minXp = next.getMinXp();

            String[] barAndPercentage = buildBarAndPercentage(xp, minXp);

            account.send(current.getFullName() + barAndPercentage[0] + next.getFullName() + barAndPercentage[1],
                    "");
        }
    }

    protected static String[] buildBarAndPercentage(int current, int max) {
        return new String[]{
                " §8[" + Util.createProgressBar(ChatColor.GREEN, ChatColor.GRAY, "|", current, max, 50) + "§8] ",
                " §7(" + Util.formatNumberWithLetter(current) + "/" + Util.formatNumberWithLetter(max) + ") "
                + Util.percentage(current, max) + "%"
        };
    }
}
