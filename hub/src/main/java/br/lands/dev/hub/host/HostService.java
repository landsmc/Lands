package br.lands.dev.hub.host;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.api.arcade.slime.SlimeWorldApi;
import br.lands.dev.hub.Hub;
import br.lands.dev.hub.host.assets.HostInfo;
import br.lands.dev.hub.user.User;
import com.grinderwolf.swm.api.world.SlimeWorld;
import com.grinderwolf.swm.api.world.properties.SlimeProperties;
import com.grinderwolf.swm.api.world.properties.SlimePropertyMap;
import com.grinderwolf.swm.nms.SlimeNMS;
import com.grinderwolf.swm.nms.v1_8_R3.v1_8_R3SlimeNMS;
import com.grinderwolf.swm.plugin.SWMPlugin;
import com.grinderwolf.swm.plugin.config.WorldData;
import com.grinderwolf.swm.plugin.loaders.LoaderUtils;
import com.grinderwolf.swm.plugin.loaders.file.FileLoader;
import lombok.Getter;
import org.apache.commons.lang3.RandomStringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
public class HostService {

    private final List<Host> hostList;

    public HostService() {
        hostList = new ArrayList<>();
//        FileLoader fileLoader = (FileLoader) LoaderUtils.getLoader("file");
//        WorldData worldData = new WorldData();
//        worldData.setWorldType("VOID");
//        try {
//            SlimePropertyMap properties = new SlimePropertyMap();
//
//            properties.setBoolean(SlimeProperties.ALLOW_ANIMALS, false);
//            properties.setBoolean(SlimeProperties.ALLOW_MONSTERS, false);
//            properties.setString(SlimeProperties.WORLD_TYPE, "flat");
//            properties.setInt(SlimeProperties.SPAWN_X, 0);
//            properties.setInt(SlimeProperties.SPAWN_Y, 64);
//            properties.setInt(SlimeProperties.SPAWN_Z, 0);
//            properties.setString(SlimeProperties.DIFFICULTY, "normal");
//            properties.setBoolean(SlimeProperties.PVP, true);
//            this.arcadeWorld = SlimeWorldApi.loadWorld(fileLoader, "map", true, properties);
//            this.nms = new v1_8_R3SlimeNMS();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    public void onEnable() {
        SlimeWorldApi.removeWorldsFromFileLoader();

        var fileConfiguration = Hub.getInstance().getConfig();

        for (int id = fileConfiguration.getInt("identifier.start"); id <= fileConfiguration.getInt("identifier.end"); id++) {

            String worldName = "ls#" + RandomStringUtils.randomAlphabetic(4);

//            SlimeWorldApi.generateWorld(nms, arcadeWorld.clone(worldName), false);
            int finalId = id;
            SlimeWorldApi.cloneWorldFromTemplate(SWMPlugin.getInstance(), "map", worldName, () -> {
                World world = Bukkit.getWorld(worldName);
                setupWorld(world);
                getHostList().add(new Host(finalId, world));
            });
        }

        int maxPlayers = 15;

        for (Host host : getHostList()) {
            maxPlayers += host.getMaxPlayers();
        }
    }

    public void connect(User user, HostInfo hostInfo) {
        int hostId = hostInfo.getId();

        if (user.getHost().getId() == hostId) {
            return;
        }

        if (!user.getAccount().hasGroup(GroupType.APEX) && hostInfo.getPlayerCount() >= hostInfo.getMaxPlayers()) {
            user.getPlayer().sendMessage("§cEsta sala está cheia. Ultrapasse esse limite adquirindo o pacote APEX ou superior em §e" + Constant.SERVER_STORE);
            return;
        }

        if (getHostList().stream().anyMatch(host -> host.getId() == hostId)) {
            getHost(hostId).join(user);
        } else {

            ArcadeRoute gameRouteEntry = ArcadeRoute.builder()
                    .mapId(hostId).build();

            user.getAccount().redirectTo(gameRouteEntry);
            //user.getAccount().connect(new ServerRedirection(user.getUniqueId(), new ServerRoute(Core.getServerController().getLocalServer().getPort(), Core.GSON.toJson(gameRouteEntry))));
        }
    }

    public Optional<Host> getBestHost() {
        return getHostList().stream().min((o1, o2) -> Boolean.compare(o1.getPercentage() > 50, o2.getPercentage() > 50));
    }

    public Optional<Host> getHost(World world) {
        return getHostList().stream().filter(host -> host.getWorld().getUID().equals(world.getUID())).findFirst();
    }

    public Host getHost(final int id) {
        return getHostList().stream().filter(host -> host.getId() == id).findFirst().orElse(null);
    }

    protected void setupWorld(final World world) {
        world.setSpawnLocation(0, 60, 0);

        world.setGameRuleValue("doMobSpawning", "false");
        world.setGameRuleValue("doFireTick", "false");
        world.setGameRuleValue("mobGriefing", "false");
        world.setGameRuleValue("doTileDrops", "false");
        world.setGameRuleValue("doEntityDrops", "false");
        world.setGameRuleValue("commandBlockOutput", "false");
        world.setGameRuleValue("doDaylightCycle", "false");
        world.setGameRuleValue("logAdminCommands", "false");
        world.setGameRuleValue("randomTickSpeed", "0");

        world.setTime(6000L);
        world.setDifficulty(Difficulty.NORMAL);
        world.setAutoSave(false);
    }
}