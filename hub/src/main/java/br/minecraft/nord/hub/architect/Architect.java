package br.minecraft.nord.hub.architect;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.minecraft.nord.hub.Hub;
import br.minecraft.nord.hub.user.User;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.arcade.category.ArcadeCategory;
import br.minecraft.nord.engine.arcade.room.map.location.SignedLocation;
import br.minecraft.nord.engine.bukkit.BukkitEngine;
import br.minecraft.nord.engine.bukkit.api.hologram.type.server.HologramServer;
import br.minecraft.nord.engine.bukkit.api.npc.action.NpcAction;
import br.minecraft.nord.engine.bukkit.api.npc.type.client.NpcClient;
import br.minecraft.nord.engine.bukkit.api.npc.type.server.NpcServer;
import br.minecraft.nord.engine.event.IgnoreEvent;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.profile.metadata.tag.builder.TagBuilder;
import br.minecraft.nord.engine.profile.metadata.tag.builder.enums.TagCategory;
import br.minecraft.nord.engine.profile.metadata.toggle.Toggle;
import br.minecraft.nord.engine.server.enums.ServerType;
import br.minecraft.nord.engine.util.Util;
import br.minecraft.nord.engine.util.list.StringUtil;
import br.minecraft.nord.engine.util.list.WorldUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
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

    public void load() {
        handleEntities();

        WorldUtil.setup(getWorld());

        Bukkit.getPluginManager().registerEvents(this, Hub.getInstance());
    }

    public void unload() {

    }

    public World getWorld() {
        return Bukkit.getWorlds().get(0);
    }

    public void join(Player player) {
        User user = (User) User.of(player.getUniqueId());

        Profile account = user.getProfile();

        handleSidebar(user);
        handleHotbar(player);

        if (account.isVip()) {
            player.setFlying(true);

            TagBuilder tag = account.getTag();

            if (!tag.isCategory(TagCategory.STAFF)) {
                String message = JOIN_MESSAGES.get(Engine.getRandom().nextInt(JOIN_MESSAGES.size()));

                Engine.getProfileController().list().forEach(target -> target.send(tag.getPrefix() + account.getNickname() + "§6 " + message));
            }
        }

        Location location = getLocation("npc_stats");

        /* Renderizar NPC de suas estatísticas */
        if (location != null) {
            CompletableFuture.runAsync(() -> {
                NpcClient stats = BukkitEngine.getManager().getNpc().spawnClient(player, location,
                        account.getSkin().getValue(), account.getSkin().getSignature());

                stats.setContact(true);
                stats.setAction((target, action) -> {
                    Profile clicker = Engine.getProfileController().of(target.getUniqueId());

                    if (clicker != null) {
                    }
                });

                stats.display();
            });
        }
    }

    public void quit(Player player) {
    }

    public abstract void handleSidebar(User user);

    public void chat(Player player, String message) {

    }

    public void handleEntities() {
    }

    public Vector getSlimeJump(Vector direction) {
        return new Vector(0, 0, 0);
    }

    public Location getLocation(String name) {
        return locations.stream()
                .filter(location -> location.getName().equalsIgnoreCase(name))
                .map(location -> location.getSynthetic().of(Bukkit.getWorlds().get(0)))
                .findFirst()
                .orElse(null);
    }

    public List<SignedLocation> getLocationsByName(String name) {
        return locations.stream()
                .filter(location -> location.getName().startsWith(name))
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
        Toggle toggle = profile.getToggle();

        PlayerInventory inv = player.getInventory();

        inv.clear();
        inv.setArmorContents(null);
    }

    public void handleStatsNpc(Location location) {
        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer("stats_" + getServer().name().toLowerCase(), location);

        hologram.setText(Arrays.asList(
                "§6§lSUAS ESTATÍSTICAS",
                "§eClique para ver"
        ));
    }

    public NpcServer handleNpc(String name, Location location, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(name.toLowerCase(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + name.toUpperCase(),
                "§e" + Util.formatNumber(0) + " jogando."
        ));

        return npc;
    }

    public void handleServerNpc(ServerType server, Location location, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.setAction((player, action) -> {
            User user = (User) User.of(player.getUniqueId());

//            if (user != null)
//                user.getProfile().redirect(server);
        });

        npc.setContact(true);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(server.name().toLowerCase(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + server.getName().toUpperCase(),
                "§e" + Util.formatNumber(Engine.getServerData().getOnlinePlayers(server)) + " jogando."
        ));
    }

    public void handleArcadeNpc(ArcadeCategory arcade, Location location, NpcAction action, String value, String signature) {
        NpcServer npc = BukkitEngine.getManager().getNpc().spawnServer(location, value, signature);

        npc.setContact(true);
        npc.setAction(action);

        npc.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer(arcade.getId(), location);

        hologram.setText(Arrays.asList(
                "§6§l" + (arcade.equals(ArcadeCategory.NONE) ? "§k?????" : arcade.getName().toUpperCase()),
                "§e" + Util.formatNumber(arcade.getPlayingNow()) + " jogando."
        ));
    }

    public void handleArcadeNpc(ArcadeCategory arcade, Location location, String value, String signature) {
        handleArcadeNpc(arcade, location, (player, action) -> {
        }, value, signature);
    }
}