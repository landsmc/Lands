package br.lands.dev.hub.architect;

import br.lands.dev.engine.api.collectible.CollectibleCategory;
import br.lands.dev.engine.api.collectible.type.join.JoinCollectible;
import br.lands.dev.engine.bukkit.util.bossbar.Bossbar;
import br.lands.dev.hub.architect.objects.JoinMessage;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.map.location.SignedLocation;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.stats.BedWarsStatsMenu;
import br.lands.dev.engine.bukkit.menu.account.AccountMenu;
import br.lands.dev.engine.bukkit.menu.account.stats.StatsViewMenu;
import br.lands.dev.engine.member.type.hub.HubMember;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.menu.collectible.CollectibleMenu;
import br.lands.dev.hub.menu.navigation.arcade.ArcadeMenu;
import br.lands.dev.hub.menu.navigation.mode.ModeSelectorMenu;
import br.lands.dev.hub.menu.navigation.room.RoomSelectorMenu;
import br.lands.dev.hub.user.User;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.hologram.type.server.HologramServer;
import br.lands.dev.engine.bukkit.api.npc.touch.Touch;
import br.lands.dev.engine.bukkit.api.npc.list.client.NpcClient;
import br.lands.dev.engine.bukkit.api.npc.list.server.NpcServer;
import br.lands.dev.engine.event.IgnoreEvent;
import br.lands.dev.engine.account.metadata.tag.builder.TagBuilder;
import br.lands.dev.engine.account.metadata.tag.builder.enums.TagCategory;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.StringUtil;
import br.lands.dev.engine.util.list.WorldUtil;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Getter
@RequiredArgsConstructor
@IgnoreEvent
public abstract class Architect implements Listener {

    private final String id = StringUtil.generateLetterCode(4) + Engine.getServerId();
    private final ServerType server;

    private final List<JoinMessage> joinMessages = new ArrayList<>();

    private final List<SignedLocation> locations = new ArrayList<>();
    private final List<Location> slimeLocations = new ArrayList<>();

    private static final List<String> VIP_WELCOME_MESSAGE = Arrays.asList(
            "entrou no lobby!",
            "se conectou!",
            "chegou chegando!",
            "invadiu o lobby!",
            "marcou presença!",
            "acabou de aterrissar!"
    );

    private static final List<String> WELCOME_SUBTITLE = Arrays.asList(
            "§eBem-vindo!",
            "§eSentimos a sua falta!",
            "§ePronto para a diversão?",
            "§eDor hoje, glória amanhã."
    );

    public void load() {
        WorldUtil.setup(getWorld());

        handleEntities();
        handleSlimeEffects();

        Bukkit.getPluginManager().registerEvents(this, Hub.getInstance());
    }

    public void unload() {

    }

    public void join(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        HubMember member = Engine.getMemberController().of(player.getUniqueId(), HubMember.class);

        handleSidebar(user);
        handleHotbar(player);

        if (account.isVip()) {
            player.setAllowFlight(true);
            player.setFlying(true);

            TagBuilder tag = account.getTag();

            if (!tag.isCategory(TagCategory.STAFF) && !tag.isCategory(TagCategory.NONE) && account.getToggle().isJoinMessageEnabled()) {
                JoinCollectible join = (JoinCollectible) member.getActiveCollectible(CollectibleCategory.JOIN);

                if (join != null) {
                    Engine.getAccountController().list().forEach(target -> target.send(join.toList(tag.getPrefix() + account.getNickname())));
                } else {
                    String message = tag.getPrefix() + account.getNickname() + "§6 "
                            + VIP_WELCOME_MESSAGE.get(Engine.getRandom().nextInt(VIP_WELCOME_MESSAGE.size()));

                    Engine.getAccountController().list().forEach(target -> target.send(message));
                }
            }
        }

        // Enviar título
        String welcomeSubTitle = WELCOME_SUBTITLE.get(Engine.getRandom().nextInt(WELCOME_SUBTITLE.size()));

        account.title(Constant.SERVER_TITLE, welcomeSubTitle);

        Bukkit.getScheduler().runTaskLater(Hub.getInstance(), () -> {
            String[] colorSequence = new String[]{"§d§l", "§e§l", "§6§l", "§a§l"};
            new BukkitRunnable() {
                int index = 0;

                @Override
                public void run() {
                    if (index >= colorSequence.length)
                        index = 0;

                    String color = colorSequence[index++];
                    Bossbar bossbar = BukkitEngine.getInstance().getBossbarController().getBossbar(player);
                    if (bossbar != null)
                        bossbar.setMessage(color + "Adquira ranks e tags em §7» §b" + Constant.SERVER_WEBSITE);
                }
            }.runTaskTimer(Hub.getInstance(), 0L, 20L);
        }, 20L);

        joinMessages.stream().filter(JoinMessage::isEnabled).forEach(message -> account.send(Util.color(message.getContent())));

        Location location = getLocation("npc_stats");

        /* Renderizar NPC de suas estatísticas */
        if (location != null) {
            CompletableFuture.runAsync(() -> {
                NpcClient stats = BukkitEngine.getManager().getNpc().spawnClient(player, location,
                        account.getSkin().getValue(), account.getSkin().getSignature());

                stats.setContact(true);
                stats.setTouch((target, action) -> {
                    if (server == ServerType.HUB_BEDWARS)
                        new BedWarsStatsMenu(target, null).build();
                    else
                        new StatsViewMenu(target, target.getUniqueId(), server.getRealServer(), null).build();
                });

                stats.display();
            });
        }

        player.setGameMode(GameMode.ADVENTURE);
    }

    public void quit(Player player) {
        Engine.getHubData().startExpiration(player.getUniqueId());

        Engine.getMemberController().remove(player.getUniqueId(), HubMember.class);
    }

    public abstract void handleSidebar(User user);

    public void chat(Player player, String message) {
    }

    public void handleEntities() {
    }

    public Vector getSlimeJump(Vector direction) {
        return new Vector(0, 0, 0);
    }

    public World getWorld() {
        return Bukkit.getWorlds().get(0);
    }

    public Location getSpawn() {
        return getLocation("spawn");
    }

    public Location getLocation(String name) {
        return locations.stream()
                .filter(location -> location.name().equalsIgnoreCase(name))
                .map(location -> location.synthetic().of(getWorld()))
                .findFirst()
                .orElse(null);
    }

    public List<SignedLocation> getLocationsByName(String name) {
        return locations.stream()
                .filter(location -> location.name().startsWith(name))
                .collect(Collectors.toList());
    }

    public List<Location> getLocationsByKey(String... names) {
        List<Location> list = new ArrayList<>();

        for (String name : names) {
            Location location = getLocation(name);

            if (location != null)
                list.add(location);
        }

        return list;
    }

    public void handleHotbar(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Account account = user.getAccount();

        PlayerInventory inv = player.getInventory();

        player.getInventory().clear();

        inv.setItem(0, Item.of(Material.COMPASS, "§aSelecionar modo")
                .interact(event -> new ModeSelectorMenu(event.getPlayer()).build()));

        inv.setItem(1, Item.of(Material.SKULL_ITEM, 3, "§aMeus dados")
                .skullByBase64(account.getSkin().getValue())
                .interact(event -> new AccountMenu(event.getPlayer()).build()));

        inv.setItem(4, Item.of(Material.CHEST, "§aColecionáveis")
                .interact(event -> new CollectibleMenu(event.getPlayer()).build()));

        inv.setItem(7, Item.of(Material.INK_SACK, user.isVisiblePlayers() ? 10 : 8,
                "§fJogadores: " + (user.isVisiblePlayers() ? "§aVisíveis" : "§cInvisíveis")));

        inv.setItem(8, Item.of(Material.ACACIA_DOOR_ITEM, "§aSelecionar lobby")
                .interact(event -> new RoomSelectorMenu(event.getPlayer()).build()));
    }

    public void handleStatsNpc(Location location) {
        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer("stats_" + getServer().name().toLowerCase(), location);

        hologram.setText(Arrays.asList(
                "§6§lSUAS ESTATÍSTICAS",
                "§eClique para ver"
        ));
    }

    public NpcServer handleNpc(String name, Location location, String value, String signature, boolean news) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(name.toLowerCase(), location);

        List<String> texts = new ArrayList<>();

        if (news)
            texts.addAll(List.of(
                    "§d§lNOVIDADES!",
                    ""));

        texts.addAll(List.of(
                "§6§l" + name.toUpperCase(),
                "§e0 jogando."
        ));

        hologram.setText(texts);

        return npc;
    }


    public NpcServer handleNpc(String name, Location location, String value, String signature) {
        return handleNpc(name, location, value, signature, false);
    }

    public NpcServer handleNpc(String name, Location location, Touch touch, String value, String signature) {
        return handleNpc(name, location, touch, List.of(), value, signature);
    }

    public NpcServer handleNpc(String name, Location location, Touch touch, List<String> texts, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.setTouch(touch);
        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(name.toLowerCase(), location);

        hologram.setText(texts);

        return npc;
    }

    public void handleManoelNpc(Location location) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, Constant.MANOEL_SKIN_VALUE, Constant.MANOEL_SKIN_SIGNATURE);

        npc.setTouch((player, action) -> player.performCommand("store"));

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer("manoel_" + server.name().toLowerCase(), location);

        hologram.setText(Arrays.asList(
                "§d§lNOVIDADES!",
                "§6§lSEU MANOEL",
                "§eClique para ver."
        ));
    }

    public NpcServer handleServerNpc(ServerType server, Location location, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.setTouch((player, action) -> {
            User user = (User) User.of(player.getUniqueId());

            if (user != null)
                user.getAccount().redirectTo(server);
        });

        npc.setContact(true);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(server.name().toLowerCase(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + server.getName().toUpperCase(),
                "§e" + Util.formatNumber(Engine.getServerData().getOnlinePlayers(server)) + " jogando."
        ));

        return npc;
    }

    public void handleArcadeNpc(ArcadeType arcade, Location location, Touch action, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.setContact(true);
        npc.setTouch(action);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(arcade.id(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + (arcade.equals(ArcadeType.NONE) ? "§k?????" : (arcade.getBuilder().isOnlySlotName() ? arcade.getSlot().getName().toUpperCase() : arcade.getName().toUpperCase())),
                "§e" + Util.formatNumber(arcade.getPlayingNow()) + " jogando."
        ));
    }

    public void handleArcadeNpc(ArcadeType arcade, Location location, String value, String signature) {
        handleArcadeNpc(arcade, location, (player, action) -> new ArcadeMenu(player, arcade, null, null).build(), value, signature);
    }

    public void handleSlimeEffects() {
        if (slimeLocations.isEmpty()) {
            Location base = getLocation("slime_location");

            if (base == null) return;

            int radius = 5;
            int count = 0;

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    Location blockLoc = base.clone().add(x, 0, z);

                    if (blockLoc.getBlock().getType() != Material.SLIME_BLOCK) continue;

                    Location slime = blockLoc.clone().add(0.5, 0.9, 0.5);
                    slimeLocations.add(slime);
                    count++;
                }
            }

            Engine.getLogger().info(count + " blocos de slime registrados para efeito.");
        }

        slimeLocations.forEach(this::handleSlimeEffect);
    }

    protected void handleSlimeEffect(Location loc) {
        if (loc == null || loc.getWorld() == null) return;

        loc.getWorld().spigot().playEffect(
                loc,
                Effect.HAPPY_VILLAGER,
                0, 0,
                0f, 0f, 0f, 0f,
                10, 30
        );
    }
}