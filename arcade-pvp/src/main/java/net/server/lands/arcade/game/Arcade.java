package net.server.lands.arcade.game;

import com.grinderwolf.swm.plugin.SWMPlugin;
import net.server.lands.arcade.PvP;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.slime.SlimeWorldApi;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.server.HologramServer;
import net.server.lands.engine.bukkit.api.npc.list.server.NpcServer;
import net.server.lands.engine.event.IgnoreEvent;
import net.server.lands.engine.util.Util;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.io.File;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@IgnoreEvent
public abstract class Arcade extends ArcadeHandler {

    private final File mapSource;

    public Arcade(ArcadeType arcade, String mapSource, Integer minRooms, Integer maxRooms) {
        super(arcade, mapSource, minRooms, maxRooms);

        this.mapSource = new File(PvP.getInstance().getDataFolder().getAbsolutePath() + "/maps");
    }

    public abstract void handleSidebar(User user);

    @Override
    public boolean handle() {
        Engine.getLogger().info("Iniciando " + getName() + "...");

        if (!loadMaps(mapSource)) return false;

        List<Map> availableMaps = getMaps();

        if (availableMaps.isEmpty()) {
            Engine.getLogger().warning("Nenhum mapa disponível para " + getName() + ".");
            return false;
        }

        int numRooms = getMinRooms();
        int mapIndex = 0;

        for (int i = 0; i < numRooms; i++) {
            Map map = availableMaps.get(mapIndex);

            if (createArena(map, Slot.NONE) == null) return false;

            mapIndex = (mapIndex + 1) % availableMaps.size();
        }

        Engine.getLogger().info("Modo de jogo " + getName() + " iniciado com sucesso.");
        return true;
    }

    @Override
    public void disable() {
        Engine.getLogger().info("Encerrando jogo " + getName() + "...");

        getArenas().clear();

        Engine.getLogger().info("O jogo " + getName() + " foi desligado com sucesso!");
    }

    public Arena createArena(Map map, Slot slot) {
        Instant now = Instant.now();

        int id = (getIdCounter().getAndIncrement() + 1);

        Arena arena = new Arena(id, this, map, slot);

        Engine.getLogger().info("[" + getName() + "/" + id + "] Criando arena...");

        String templateName = getType().getName(), // Arena, FPS, MLG
                worldName = templateName + "-" + id;

        SlimeWorldApi.cloneWorldFromTemplate(SWMPlugin.getInstance(), templateName, worldName, () -> {
            loadEntities(arena);

            arena.setLoaded(true);

            getArenas().add(arena);

            Engine.getLogger().info("[" + getName() + "/" + id + "] Arena criada com sucesso. (Tempo médio: " + Util.formatInstant(now) + ")");
        });

        return arena;
    }

    @Override
    public Arena matchMaking(UUID sender, ArcadeRoute route) {
        return (Arena) getArenas().stream().findFirst().orElse(null);
    }

    public void handleDeath(User user, User killer) {

    }

    public void timer(Arena arena) {

    }

    public void join(User user) {
        handleSidebar(user);
        buildHotbar(user.getProfile().player());
    }

    public void loadEntities(Arena arena) {

    }

    public boolean isValid(Player player) {
        User user = (User) User.of(player.getUniqueId());

        return user != null && user.getArcade().getType() == getType() && user.isPlayer();
    }

    public void buildHotbar(Player player) {
        player.clearInventory();
    }

    public void handleLauncher(Player player, Vector direction) {
        User user = (User) User.of(player.getUniqueId());

        if (user == null) return;

        user.setLauncher(true);

        player.setVelocity(direction);
        player.playSound(Sound.FIREWORK_LAUNCH);
    }

    public void buildNpcHub(Arena arena) {
        Location location = arena.getLocation("npc_hub");

        NpcServer hub = BukkitEngine.getManager().getNpc().spawnServer(location,
                "ewogICJ0aW1lc3RhbXAiIDogMTYwNzk2NzUxMzk2OCwKICAicHJvZmlsZUlkIiA6ICI5ZDEzZjcyMTcxM2E0N2U0OTAwZTMyZGVkNjBjNDY3MyIsCiAgInByb2ZpbGVOYW1lIiA6ICJUYWxvZGFvIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzExMzA4NmQzZGE5YjM2MmM2YjVkMzUwMzBjYmZhODVkYzVhZTZhMzIzZmFmZjg0NmIwM2UwMjcyODM3ZThjOTIiCiAgICB9CiAgfQp9",
                "iLNUhkwBQoPF/SXKMc1H0xApIBt6zJLh9doS59OXHoyoeBu83eUYqLM8yYjx2mn2b1HwSKWP3Zzrf0VqBkaHAm52plnpaUWHD3028W7VHzCLRgePDJlv4fhHfBl3o3zQPDkplIWiLoeeK1ipxqdcEnJj3dawe0+W2iHXDQ1xXDJu83VzpzB1tuVcvcw8bmP5LmWh2DuF0SniGgAfuRFL+8OcYMUU68MzMuSgZJj/aN1Ihmfav5GZusTpDqJFxarqRwcFeQtng7Kpfd3WxGAP6nUmeqTOjRQ2MOP0OLRmVr3WfkfN9YvIepLTSv3QjgRU4rAnC88Hhu8gdLBH+9cf2LH6WcpNKTuW/e33T94ji6PMXiZbqHMNS7XQWDuTmaxBkc2Zgecv4rNc1/6jjb7vqjVH48jELlnMTJtOpAFaPxXmzAAReo4iTLD3Q6KzdRNY/4xzp9id5VqDfvkKbySZ2I5KrAlaAs0zU2sKf+lGWeh7CSrILmbgUZmh7t8oxwTiHxsxtCR2hktkKsK7KAZM2PhAOH23n2Ltf4Fnmp6m7rWdsYJKUx3aSOFUNTeV/qbIzkGfSBrrqBjEKNIOKAFuYBh+3Ozu2QuPD66ZaAWFx86mmiO43eDuPcpl+AmwAB00SmbW05XzADoSZqt1fzIuXQphPid/+f0GKO4Fuj6uq50=");

        hub.setTouch((player, action) -> new ProfileCommandProcessMessage(player.getUniqueId(), "lobby", ProfileCommandProcessMessage.CommandServerType.PROXY).submit());
        hub.setHand(Item.of(Material.ACACIA_DOOR_ITEM));

        hub.setContact(true);

        hub.display();

        HologramServer hologram = BukkitEngine.getManager().getHologram().spawnServer("arena_hub", location);

        hologram.setText(Arrays.asList(
                "§6§lVOLTAR AO LOBBY",
                "§eClique para voltar"
        ));
    }
}
