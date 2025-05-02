package net.server.lands.hub.architect;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.arcade.objects.room.map.location.SignedLocation;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.menu.arcade.type.bedwars.stats.BedWarsStatsMenu;
import net.server.lands.engine.bukkit.menu.profile.ProfileMenu;
import net.server.lands.engine.bukkit.menu.profile.stats.StatsViewMenu;
import net.server.lands.engine.profile.member.type.hub.HubMember;
import net.server.lands.hub.Hub;
import net.server.lands.hub.menu.collectible.CollectibleMenu;
import net.server.lands.hub.menu.navigation.arcade.ArcadeMenu;
import net.server.lands.hub.menu.navigation.mode.ModeSelectorMenu;
import net.server.lands.hub.menu.navigation.room.RoomSelectorMenu;
import net.server.lands.hub.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.server.HologramServer;
import net.server.lands.engine.bukkit.api.npc.touch.Touch;
import net.server.lands.engine.bukkit.api.npc.list.client.NpcClient;
import net.server.lands.engine.bukkit.api.npc.list.server.NpcServer;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.StringUtil;
import net.server.lands.engine.util.list.WorldUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.PlayerInventory;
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

    private final List<SignedLocation> locations = new ArrayList<>();

    private static final List<String> JOIN_MESSAGES = Arrays.asList(
            "entrou no lobby!",
            "se conectou!",
            "chegou chegando!",
            "invadiu o lobby!",
            "marcou presença!",
            "acabou de aterrissar!"
    );

    private static final List<String> WELCOME_SUBTITLE = Arrays.asList(
            "§eBem-vindo(a)!",
            "§eSentimos a sua falta!",
            "§ePronto para a diversão?",
            "§eDor hoje, glória amanhã."
    );

    public void load() {
        handleEntities();

        WorldUtil.setup(getWorld());

        Bukkit.getPluginManager().registerEvents(this, Hub.getInstance());
    }

    public void unload() {

    }

    public void join(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Profile profile = user.getProfile();

        handleSidebar(user);
        handleHotbar(player);

        if (profile.isVip()) {
            player.setFlying(true);

            TagBuilder tag = profile.getTag();

            if (!tag.isCategory(TagCategory.STAFF) && !tag.isCategory(TagCategory.NONE)) {
                String message = JOIN_MESSAGES.get(Engine.getRandom().nextInt(JOIN_MESSAGES.size()));

                Engine.getProfileController().list().forEach(target -> target.send(tag.getPrefix() + profile.getNickname() + "§6 " + message));
            }
        }

        // Enviar título
        String welcomeSubTitle = WELCOME_SUBTITLE.get(Engine.getRandom().nextInt(WELCOME_SUBTITLE.size()));

        profile.title(Constant.SERVER_TITLE, welcomeSubTitle);

        Location location = getLocation("npc_stats");

        /* Renderizar NPC de suas estatísticas */
        if (location != null) {
            CompletableFuture.runAsync(() -> {
                NpcClient stats = BukkitEngine.getManager().getNpc().spawnClient(player, location,
                        profile.getSkin().getValue(), profile.getSkin().getSignature());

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

        Profile profile = user.getProfile();

        PlayerInventory inv = player.getInventory();

        player.clearInventory();

        inv.setItem(0, Item.of(Material.COMPASS, "§aSelecionar modo")
                .interact(event -> new ModeSelectorMenu(event.getPlayer()).build()));

        inv.setItem(1, Item.of(Material.SKULL_ITEM, 3, "§aMeus dados")
                .skullByBase64(profile.getSkin().getValue())
                .interact(event -> new ProfileMenu(event.getPlayer()).build()));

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

    public void handleServerNpc(ServerType server, Location location, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.setTouch((player, action) -> {
            User user = (User) User.of(player.getUniqueId());

            if (user != null)
                user.getProfile().redirectTo(server);
        });

        npc.setContact(true);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(server.name().toLowerCase(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + server.getName().toUpperCase(),
                "§e" + Util.formatNumber(Engine.getServerData().getOnlinePlayers(server)) + " jogando."
        ));
    }

    public void handleArcadeNpc(ArcadeType arcade, Location location, Touch action, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.setContact(true);
        npc.setTouch(action);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(arcade.id(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + (arcade.equals(ArcadeType.NONE) ? "§k?????" : arcade.getName().toUpperCase()),
                "§e" + Util.formatNumber(arcade.getPlayingNow()) + " jogando."
        ));
    }

    public void handleArcadeNpc(ArcadeType arcade, Location location, String value, String signature) {
        handleArcadeNpc(arcade, location, (player, action) -> new ArcadeMenu(player, arcade, null, null).build(), value, signature);
    }
}