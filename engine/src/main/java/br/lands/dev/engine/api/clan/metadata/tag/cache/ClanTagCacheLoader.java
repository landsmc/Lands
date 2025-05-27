package br.lands.dev.engine.api.clan.metadata.tag.cache;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import br.lands.dev.engine.api.clan.metadata.tag.enums.ClanTagCategory;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.util.list.JsonLoader;
import br.lands.dev.engine.util.list.TimeUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.*;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static br.lands.dev.engine.util.list.JsonUtil.getAsBoolean;
import static br.lands.dev.engine.util.list.JsonUtil.getAsString;

public class ClanTagCacheLoader {

    @Getter
    private final static Set<ClanTagBuilder> cache;

    static {
        cache = new LinkedHashSet<>(Collections.singletonList(ClanTagBuilder.normal()));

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

                String colorName = getAsString(json, "color");

                ChatColor color = Arrays.stream(ChatColor.values())
                        .filter(c -> c.name().equalsIgnoreCase(colorName) || c.getName().equalsIgnoreCase(colorName))
                        .findFirst()
                        .orElse(ChatColor.WHITE);

                GroupType group = json.has("group") ? GroupType.fromName(getAsString(json, "group")) : GroupType.DEFAULT;

                if (group == null)
                    group = GroupType.DEFAULT;

                String packet = json.has("packet") ? getAsString(json, "packet") : "";

                ClanTagCategory category = json.has("category") ? ClanTagCategory.fromName(getAsString(json, "category")) : ClanTagCategory.ALL;

                if (category == null)
                    category = ClanTagCategory.ALL;

                List<String> lore = new ArrayList<>();

                if (json.has("lore")) {
                    JsonArray loreArray = json.getAsJsonArray("lore");

                    loreArray.forEach(item -> lore.add(item.getAsString()));
                }

                boolean free = !json.has("free") || getAsBoolean(json, "free");

                long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();

                cache.add(ClanTagBuilder.builder()
                        .name(name)
                        .color(color)
                        .group(group)
                        .packet(packet)
                        .category(category)
                        .lore(lore)
                        .free(free)
                        .createdAt(createdAt)
                        .build());

            } catch (Exception e) {
                Engine.getLogger().log(Level.SEVERE, "[ClanTag] Erro ao tentar ler o elemento", e);
            }
        });
    }

    public static List<ClanTagBuilder> list(Predicate<ClanTagBuilder> builderPredicate) {
        return cache.stream().filter(builderPredicate).collect(Collectors.toList());
    }

    public static ClanTagBuilder fromName(String name) {
        return cache.stream()
                .filter(tag -> tag.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static ClanTagBuilder normal() {
        return fromName(ClanTagBuilder.normal().id());
    }
}
