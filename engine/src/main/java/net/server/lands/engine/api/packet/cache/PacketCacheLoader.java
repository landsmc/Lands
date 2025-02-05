package net.server.lands.engine.api.packet.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.packet.PacketBuilder;
import net.server.lands.engine.api.packet.benefits.PacketBenefits;
import net.server.lands.engine.util.list.JsonLoader;
import net.server.lands.engine.util.list.TimeUtil;

import java.util.*;
import java.util.logging.Level;

import static net.server.lands.engine.util.list.JsonUtil.*;

public class PacketCacheLoader {

    @Getter
    private final static Set<PacketBuilder> packetList = new LinkedHashSet<>();

    static {
        handle();
    }

    private static void handle() {
        try {
            JsonArray packetsArray = JsonLoader.getArrayFromResource("/packets.json");

            if (packetsArray == null || packetsArray.size() == 0) return;

            packetsArray.forEach(packetElement -> {
                JsonObject json = packetElement.getAsJsonObject();

                if (!json.has("id") || getAsString(json, "id").isEmpty()
                        || !json.has("name") || getAsString(json, "name").isEmpty()
                        || !json.has("color") || getAsString(json, "color").isEmpty())
                    throw new IllegalArgumentException("Os campos 'id', 'name' e 'color' são obrigatórios.");

                String id = getAsString(json, "id"),
                        name = getAsString(json, "name"),
                        colorId = getAsString(json, "color");

                ChatColor color = Optional.of(ChatColor.valueOf(colorId)).orElse(ChatColor.WHITE);

                List<String> lore = new ArrayList<>();

                if (json.has("lore")) {
                    JsonArray loreList = getAsArray(json, "lore");

                    if (loreList != null)
                        loreList.forEach(element -> lore.add(element.getAsString()));
                }

                int price = json.has("price") ? getAsInt(json, "price") : 0;

                boolean free = json.has("free") && getAsBoolean(json, "free");

                long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : -1L;

                PacketBenefits benefits = new PacketBenefits(new ArrayList<>(), new ArrayList<>());

                if (json.has("benefits")) {
                    JsonObject benefitsData = json.getAsJsonObject("benefits");

                    if (benefitsData.has("giveCommands")) {
                        JsonArray commands = getAsArray(benefitsData, "giveCommands");

                        if (commands != null)
                            commands.forEach(command -> benefits.getGiveCommands().add(command.getAsString()));
                    }

                    if (benefitsData.has("removeCommands")) {
                        JsonArray commands = getAsArray(benefitsData, "removeCommands");

                        if (commands != null)
                            commands.forEach(command -> benefits.getRemoveCommands().add(command.getAsString()));
                    }
                }

                PacketBuilder packet = PacketBuilder.builder()
                        .id(id)
                        .name(name)
                        .color(color)
                        .lore(lore)
                        .benefits(benefits)
                        .price(price)
                        .free(free)
                        .createdAt(createdAt)
                        .build();

                packetList.add(packet);
            });
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "[PacketCacheLoader] Erro ao tentar renderizar pacotes...", e);
        }
    }

    public static PacketBuilder fromNameOrId(String nameOrId) {
        return packetList.stream()
                .filter(packet -> packet.id().equalsIgnoreCase(nameOrId) || packet.getId().equalsIgnoreCase(nameOrId) || packet.getName().equalsIgnoreCase(nameOrId))
                .findFirst()
                .orElse(null);
    }
}
