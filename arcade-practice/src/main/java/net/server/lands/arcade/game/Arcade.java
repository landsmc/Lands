package net.server.lands.arcade.game;

import com.grinderwolf.swm.plugin.SWMPlugin;
import net.server.lands.arcade.Practice;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.ArcadeHandler;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.room.team.preset.TeamPreset;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.arcade.slime.SlimeWorldApi;
import net.server.lands.engine.util.Util;

import java.io.File;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public abstract class Arcade extends ArcadeHandler {

    private final File mapDirectory;

    public Arcade(ArcadeType type, String mapSource, Integer minRooms, Integer maxRooms) {
        super(type, mapSource, minRooms, maxRooms);

        this.mapDirectory = new File(Practice.getInstance().getDataFolder().getAbsolutePath(), "/maps");
    }

    @Override
    public boolean handle() {
        Engine.getLogger().info("[Arcade] Iniciando -> " + getName() + "...");

        if (!loadMaps(mapDirectory)) {
            Engine.getLogger().warning("[Arcade] Não foi possível carregar os mapas de " + getName() + ".");
            return false;
        }

        List<Map> mapList = getMaps();

        if (mapList.isEmpty()) {
            Engine.getLogger().warning("[Arcade] Não há mapas no modo de jogo '" + getName() + "'...");
            return false;
        }

        int minRooms = getMinRooms();

        int mapIndex = 0;
        for (int index = 0; index < minRooms; index++) {
            Map map = mapList.get(mapIndex);

            if (map == null) continue;

            if (createArena(map, getType().getSlots().get(0), RoomType.TRAIN) == null)
                return false;

            mapIndex = (mapIndex + 1) % mapList.size();
        }

        Engine.getLogger().info("[Arcade] Modo '" + getName() + "' iniciado com " + mapList.size() + " mapas.");

        return true;
    }

    @Override
    public void disable() {
        getArenas().clear();
    }

    @Override
    public Arena createArena(Map map, Slot slot, RoomType type) {
        int id = (getIdCounter().getAndIncrement() + 1);

        Engine.getLogger().info("[" + getName() + "/" + id + "] Gerando arena...");

        Arena arena = new Arena(id, this, map, slot);

        buildData(id, arena);

        return arena;
    }

    public Arena copyArena(Arena origin) {
        int id = origin.getId();

        Map map = origin.getMap();

        Engine.getLogger().info("[" + getName() + "/" + id + "] Copiando arena...");

        Arena arena = new Arena(id, origin.getArcade(), map, origin.getSlot());

        arena.setType(origin.getType());

        buildData(id, arena);

        return arena;
    }

    private void buildData(int id, Arena arena) {
        Instant start = Instant.now();

        Slot slot = arena.getSlot();

        Map map = arena.getMap();

        String[] split = map.getName().split(" ");

        String mapId = split.length > 1
                ? split[0] + "-" + split[1]
                : map.getName();

        String worldTemplate = getName().toLowerCase() + "-" + mapId.toLowerCase();

        String worldName = worldTemplate + "-" + id;

        SlimeWorldApi.cloneWorldFromTemplate(SWMPlugin.getInstance(), worldTemplate, worldName, () -> {

            final int maxPlayers = slot.getMaxPlayers();

            arena.setMinPlayers(maxPlayers);
            arena.setMaxPlayers(maxPlayers);

            List<TeamPreset> teams = arena.buildTeamList()
                    .stream()
                    .map(team -> (TeamPreset) team)
                    .collect(Collectors.toList());

            arena.getTeams().addAll(teams);

            this.handleEntities(arena);

            getArenas().add(arena);

            Engine.getLogger().info("[" + getName() + "/" + id + "] Arena gerada com sucesso. (Tempo: " + Util.formatInstant(start) + ")");
        });
    }

    /**
     * Lidar com entidades da arena, se necessário. Ex: Hologramas ou NPCs
     *
     * @param arena Arena designada
     */
    public void handleEntities(Arena arena) {
    }
}
