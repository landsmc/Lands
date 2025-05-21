package net.server.lands.engine.api.medal.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.medal.Medal;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.util.list.JsonLoader;
import net.server.lands.engine.util.list.TimeUtil;

import java.util.*;

import static net.server.lands.engine.util.list.JsonUtil.*;

public class MedalCacheLoader {

    @Getter
    private final static Set<Medal> medalList;

    static {
        medalList = new LinkedHashSet<>(Collections.singletonList(Medal.none()));

        handle();
    }

    private static void handle() {
        JsonArray medals = JsonLoader.getArrayFromResource("/medals.json");

        if (medals == null || medals.size() == 0) return;

        medals.forEach(element -> {
            JsonObject json = element.getAsJsonObject();

            if (!json.has("name") || getAsString(json, "name").isEmpty() || !json.has("color") || getAsString(json, "color").isEmpty()
                || !json.has("symbol") || getAsString(json, "symbol").isEmpty())
                throw new IllegalArgumentException("Os campos 'name', 'color' e 'symbol' são obrigatórios.");

            String name = getAsString(json, "name"),
                    symbol = getAsString(json, "symbol"),
                    colorId = getAsString(json, "color");

            ChatColor color = Optional.of(ChatColor.valueOf(colorId)).orElse(ChatColor.WHITE);

            GroupType group = GroupType.DEFAULT;

            if (json.has("group")) {
                GroupType find = GroupType.fromName(getAsString(json, "group"));

                if (find != null)
                    group = find;
            }

            Set<GroupType> onlyGroups = new HashSet<>();

            if (json.has("onlyGroups")) {

                JsonArray groups = getAsArray(json, "onlyGroups");

                if (groups != null) {
                    groups.forEach(type -> {
                        GroupType find = GroupType.fromName(type.getAsString());

                        if (find != null)
                            onlyGroups.add(find);
                    });
                }
            }

            String packet = json.has("packet") ? getAsString(json, "packet") : "";

            boolean free = json.has("free") && getAsBoolean(json, "free"),
                    bold = json.has("bold") && getAsBoolean(json, "bold");

            long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();

            int price = json.has("price") ? getAsInt(json, "price") : 0;

            Medal medal = Medal.builder()
                    .name(name)
                    .symbol(symbol)
                    .color(color)
                    .group(group)
                    .onlyGroups(onlyGroups)
                    .packet(packet)
                    .free(free)
                    .bold(bold)
                    .price(price)
                    .createdAt(createdAt)
                    .build();

            medalList.add(medal);
        });
    }

    public static Medal fromName(String name) {
        return medalList.stream()
                .filter(medal -> medal.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static Medal none() {
        return fromName(Medal.none().getName());
    }
}
