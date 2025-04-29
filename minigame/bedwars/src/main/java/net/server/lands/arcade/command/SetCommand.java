package net.server.lands.arcade.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.SneakyThrows;
import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandContext;
import net.server.lands.engine.command.CommandInheritor;
import net.server.lands.engine.command.annotation.Command;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashSet;

import static net.server.lands.engine.util.list.bukkit.MapUtil.getSignedLocation;

public class SetCommand implements CommandInheritor {

    @SneakyThrows
    @Command(name = "set", group = GroupType.MOD_PLUS)
    public void set(BukkitCommandContext context) {
        Player player = context.getPlayer();

        User user = (User) User.of(player.getUniqueId());
        String[] args = context.getArgs();

        if (args.length == 0) {
            player.sendMessage(new String[]{
                    "§cUso: /" + context.getLabel() + " <id>",
                    "§cFlags:",
                    " §f-s §7- §eRemove YAW e Pitch",
                    " §f-v §7- §ePega localização do bloco que está vendo"
            });
            return;
        }

        Arena arena = user.getArena();

        if (!arena.isState(RoomState.WAITING) && !user.getProfile().hasGroup(GroupType.ADMIN)) {
            player.sendMessage("§cA partida precisa estar em modo de espera.");
            return;
        }

        Map map = arena.getMap();
        File config = new File(map.getSource(), "config.json");

        if (!config.exists()) {
            player.sendMessage("§cArquivo de configuração do mapa '" + map.getName() + "' indisponível.");
            return;
        }

        String id = args[0].toLowerCase();
        JsonObject json = Engine.getParser().parse(new FileReader(config)).getAsJsonObject();

        if (!json.has("locations")) {
            player.sendMessage("§cLocalizações não encontradas neste mapa.");
            return;
        }

        JsonArray locations = json.getAsJsonArray("locations");

        Location location;
        if (context.hasFlag(args, "-v")) {
            location = player.getTargetBlock((HashSet<Material>) null, 5).getLocation(); // Pega o bloco que o jogador está olhando (até 5 blocos)
        } else {
            location = player.getLocation(); // Pega a localização do jogador
        }

        boolean removeYawPitch = context.hasFlag(args, "-s");

        JsonObject loc = new JsonObject();

        loc.addProperty("name", id);
        loc.addProperty("x", location.getX());
        loc.addProperty("y", location.getY());
        loc.addProperty("z", location.getZ());

        if (!removeYawPitch) {
            loc.addProperty("yaw", location.getYaw());
            loc.addProperty("pitch", location.getPitch());
        }

        boolean updated = false;

        for (int i = 0; i < locations.size(); i++) {
            JsonObject obj = locations.get(i).getAsJsonObject();
            if (obj.get("name").getAsString().equalsIgnoreCase(id)) {
                locations.set(i, loc);
                updated = true;
                break;
            }
        }

        if (!updated) {
            locations.add(loc);
        }

        json.add("locations", locations);

        try (FileWriter writer = new FileWriter(config)) {
            Engine.getGson().toJson(json, writer);
        }

        map.setConfig(json);

        map.getLocations().clear();

        locations.forEach(element -> map.getLocations().add(getSignedLocation(element)));

        if (updated) {
            player.sendMessage("§aLocalização §f'" + id + "'§a substituída com sucesso.");
        } else {
            player.sendMessage("§aLocalização §f'" + id + "'§a adicionada com sucesso.");
        }
    }

}
