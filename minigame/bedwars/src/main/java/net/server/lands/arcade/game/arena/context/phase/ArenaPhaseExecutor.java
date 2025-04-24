package net.server.lands.arcade.game.arena.context.phase;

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
import net.server.lands.engine.bukkit.api.vanish.VanishHandler;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.bukkit.util.title.TitleAnimation;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.member.objects.elo.Elo;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static net.server.lands.engine.util.list.StringUtil.StringHelper.makeCenteredMessage;

public class ArenaPhaseExecutor {

    public static void execute(Arena arena, RoomState phase) {
        List<User> users = arena.getUsers()
                .stream().filter(user -> !VanishHandler.has(user.getPlayer()))
                .collect(Collectors.toList());

        Arcade arcade = arena.getArcade();

        switch (phase) {
            case WAITING: {
                arena.setTime(0);

                users.forEach(arcade::handleSidebar);
                break;
            }
            case STARTING: {
                arena.setTime(5);

                users.forEach(arcade::handleSidebar);
                break;
            }
            case PLAYING: {
                arena.setTime(0);
                arena.setFullTime(0);

                arena.getContext().setEvent(new Event());
                arena.spawnGenerators();

                /* Definir times */
                for (Team team : arena.getTeamList()) {
                    if (team == null || team.isFull()) continue;

                    for (User user : users) {
                        if (user == null || !user.isPlayer()) continue;

                        Team userTeam = user.getTeam();

                        if (userTeam == null) {
                            Tag tag = Tag.fromColor(team.getColor().name());

                            user.setTeam(team);
                            break;
                        }
                    }
                }

                /* Atualizar dados dos jogadores */
                users.forEach(user -> {
                    Player player = user.getPlayer();

                    Team team = user.getTeam();

                    Location base = team.getSpawn();

                    if (base != null)
                        player.teleport(base);

                    Tag tag = Tag.fromColor(team.getColor().name());

                    if (tag != null) {
                        user.setTag(tag.getBuilder());
                    }

                    user.setMatches();

                    arcade.load(user);

                    arena.handleEntities(user);

                    user.getProfile().setArcadeRoute(arena, team.getCodeId(), user.getState());
                });

                arena.getAllUsers().stream().filter(UserModel::isVanish).forEach(user -> {
                    Player player = user.getPlayer();

                    user.setState(PlayerState.DIED);

                    arcade.handleSidebar(user);

                    Engine.getService().runTask(() -> arcade.handleHotbar(user), 5L);

                    arena.getPlayers().stream().filter(search -> !search.equals(player)).findFirst().ifPresent(player::teleport);
                });

                handleDestroyColiseum(arena);

                // Remover times mortos
                Engine.getService().runTask(() -> {
                    for (Team team : arena.getTeamList()) {
                        if (team.getAliveUsers().isEmpty()) {
                            Location bed = team.getBedLocation();

                            if (bed != null)
                                bed.getBlock().setType(Material.AIR);
                        }
                    }

                    arena.getAllUsers().forEach(arena::updateSidebarTeams);
                }, 5L);

                // Tocar um trovão nas ilhas
                if (arena.isType(RoomType.COMPETITIVE))
                    arena.getTeamList().forEach(team -> {
                        if (!team.isDead()) {
                            Location base = team.getSpawn();

                            if (base != null)
                                base.getWorld().strikeLightningEffect(base);
                        }
                    });

                arena.send("",
                        "§4§lAVISO: §cAliar-se com outros jogadores é proibido e resulta em punição!",
                        "");
                arena.sound(Sound.LEVEL_UP);

                arena.getAllUsers().forEach(arena::hideAndShow);

                Engine.getLogger().info("[" + arcade.getName() + "/" + arena.getId() + "/" + arena.getMap().getName() + "]" +
                        " A partida foi iniciada com " + arena.getTotalPlayers() + " jogadores!");

                break;
            }
            case ENDING: {
                arena.setTime(15);

                arcade.updateStatisticalData((Team) arena.getWinner(),
                        arena.getLosers().stream().map(team -> (Team) team).collect(Collectors.toList()));

                users.forEach(user -> {
                    CompletableFuture.runAsync(() -> arcade.load(user));

                    handleEndMessage(user, arena);
                });

                if (arena.hasWinner()) {
                    Team winner = (Team) arena.getWinner();

                    List<TeamPreset> losers = arena.getLosers().stream().map(team -> (TeamPreset) team).collect(Collectors.toList());

                    // Enviar títulos (Vitória / Derrota)
                    sendEndGameTitles(winner, losers, winner.getColor()
                            + (arena.isSlot(Slot.SOLO) ? winner.getPlayers().stream().map(HumanEntity::getName).findFirst().orElse(winner.getName()) : winner.getName())
                            + "§e venceu!");

                    // Criar mensagem de vitória
                    String winnerName = winner.getColor()
                            + (arena.isSlot(Slot.SOLO) ? winner.getPlayers().stream().map(HumanEntity::getName).findFirst().orElse(winner.getName()) : winner.getName());

                    Engine.getService().runTask(() -> {
                        for (Player winnerPlayer : winner.getPlayers()) {
                            if (winnerPlayer == null) continue;

                            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                                if (onlinePlayer == winnerPlayer || winner.getPlayers().stream().noneMatch(search -> search.getUniqueId().equals(onlinePlayer.getUniqueId())))
                                    continue;

                                System.out.println("Escondeu " + onlinePlayer.getName() + " de " + winnerPlayer.getName());

                                winnerPlayer.hidePlayer(onlinePlayer);
                            }
                        }
                    });

                    arena.send(winnerName + "§e venceu a partida.");
                }

                arena.sound(Sound.ENDERDRAGON_GROWL, 13, 1);
                break;
            }
            case RESET: {
                users.forEach(user -> {
                    Player player = user.getPlayer();

                    if (player != null)
                        player.performCommand("playagain");
                });

                SlimeWorldApi.unloadWorld(arena.getWorld(), () -> arcade.removeArena(arena));

                Engine.getService().runTask(() -> {
                    SlimeWorldApi.unloadWorld(arena.getWorld(), () -> {
                        arcade.removeArena(arena);
                        arcade.copyArena(arena);
                    });
                }, 30);

                break;
            }
        }
    }

    private static void sendEndGameTitles(TeamPreset winner, List<TeamPreset> losers, String subTitle) {
        winner.getPlayers().forEach(player -> TitleAnimation.sendWinFrame(player, subTitle));
        losers.forEach(loser -> loser.getPlayers().forEach(player -> TitleAnimation.sendDefeatFrame(player, subTitle)));
    }

    protected static void handleDestroyColiseum(Arena arena) {
        Location spawn = arena.getLocation("spawn");

        Instant now = Instant.now();

        Objects.requireNonNull(spawn, "O spawn da arena \"" + arena.getId() + "\" não foi encontrado.");

        // Dividir em partes para processar em chunks
        List<Block> blockList = Cuboid.getBlocksFromCenter(spawn, 25, 30, 5)
                .stream()
                .filter(block -> block != null && !block.isEmpty()).distinct().toList();

        int chunkSize = 100; // Número de blocos processados por execução

        AtomicInteger currentIndex = new AtomicInteger(0);

        // Início da tarefa escalonada
        new BukkitRunnable() {
            @Override
            public void run() {
                int startIndex = currentIndex.getAndAdd(chunkSize);
                if (startIndex >= blockList.size()) {
                    cancel(); // Cancelar a tarefa quando terminar
                    return;
                }

                int endIndex = Math.min(startIndex + chunkSize, blockList.size());
                for (int i = startIndex; i < endIndex; i++) {
                    Block block = blockList.get(i);

                    // Remover entidades próximas ao bloco
                    block.getWorld().getNearbyEntities(block.getLocation(), 2, 0, 2)
                            .stream()
                            .filter(entity -> entity instanceof Item)
                            .forEach(org.bukkit.entity.Entity::remove);

                    // Remover o bloco
                    block.setType(Material.AIR);
                    block.getState().update(true);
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
                makeCenteredMessage((arena.isType(RoomType.CASUAL) ? "§6" : "§5") + "§l "
                        + arcade.getServer().getName().toUpperCase() + " " + arcade.getName().toUpperCase()),
                makeCenteredMessage("§eVencedor: " + winner.getColor() + "Time " + winner.getName()),
                ""
        ));

        // Renderizar tops
        for (Top top : arena.getContext().getTops()) {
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

        winner.getPlayers().forEach(player -> TitleAnimation.sendWinFrame(player, ""));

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
