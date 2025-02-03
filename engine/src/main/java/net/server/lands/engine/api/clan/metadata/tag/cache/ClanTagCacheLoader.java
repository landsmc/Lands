package net.server.lands.engine.api.clan.metadata.tag.cache;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.util.list.JsonLoader;
import net.server.lands.engine.util.list.TimeUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;

import static net.server.lands.engine.util.list.JsonUtil.getAsBoolean;
import static net.server.lands.engine.util.list.JsonUtil.getAsString;

public class ClanTagCacheLoader {

    @Getter
    private final static Set<ClanTagBuilder> cache;

    static {
        cache = new HashSet<>();

        handle();
    }

    private static void handle() {
        JsonArray elements = JsonLoader.getArrayFromResource("/clan_tags.json");

        if (elements == null || elements.isJsonNull()) return;

        elements.forEach(element -> {
            try {
                JsonObject json = element.getAsJsonObject();

                if (!json.has("name") || getAsString(json, "name").isEmpty() || !json.has("color") || getAsString(json, "color").isEmpty()) {
                    throw new IllegalArgumentException("Os campos 'name' e 'color' são obrigatórios.");
                }

                String name = getAsString(json, "name");

                ChatColor color = Arrays.stream(ChatColor.values())
                        .filter(search -> search.name().equalsIgnoreCase(getAsString(json, "color")) || search.getName().equalsIgnoreCase(getAsString(json, "color")))
                        .findFirst()
                        .orElse(ChatColor.WHITE);

                GroupType group = json.has("group") ? GroupType.fromName(getAsString(json, "group")) : GroupType.DEFAULT;
                long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();
                boolean free = !json.has("free") || getAsBoolean(json, "free");

                cache.add(ClanTagBuilder.builder()
                        .name(name)
                        .color(color)
                        .group(group)
                        .free(free)
                        .createdAt(createdAt)
                        .build());

            } catch (Exception e) {
                Engine.getLogger().log(Level.SEVERE, "[ClanTag] Erro ao tentar ler o elemento", e);
            }
        });
    }

    public static ClanTagBuilder fromName(String name) {
        return cache.stream()
                .filter(tag -> tag.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
