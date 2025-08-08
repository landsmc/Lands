package br.lands.dev.arcade.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.SneakyThrows;
import br.lands.dev.arcade.game.arena.Arena;
import br.lands.dev.arcade.user.User;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.room.map.Map;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandContext;
import br.lands.dev.engine.command.CommandInheritor;
import br.lands.dev.engine.command.annotation.Command;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashSet;

import static br.lands.dev.engine.util.list.bukkit.MapUtil.getSignedLocation;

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

        if (!arena.isState(RoomState.WAITING) && !user.getAccount().hasGroup(GroupType.ADMIN)) {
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

        JsonArray newLocations = new JsonArray();
        boolean updated = false;

        for (int i = 0; i < locations.size(); i++) {
            JsonObject obj = locations.get(i).getAsJsonObject();
            if (obj.get("name").getAsString().equalsIgnoreCase(id)) {
                newLocations.add(loc);
                updated = true;
            } else {
                newLocations.add(obj);
            }
        }

        if (!updated) {
            newLocations.add(loc);
        }

        json.add("locations", newLocations);

        try (FileWriter writer = new FileWriter(config)) {
            Engine.getGson().toJson(json, writer);
        }

        map.setConfig(json);

        map.getLocations().clear();

        newLocations.forEach(element -> map.getLocations().add(getSignedLocation(element)));

        if (updated) {
            player.sendMessage("§aLocalização §f'" + id + "'§a substituída com sucesso.");
        } else {
            player.sendMessage("§aLocalização §f'" + id + "'§a adicionada com sucesso.");
        }
    }
}
