package br.lands.dev.engine.api.title.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.util.list.JsonAPI;
import br.lands.dev.engine.util.list.TimeUtil;
import net.md_5.bungee.api.ChatColor;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static br.lands.dev.engine.util.list.JsonUtil.*;

public class TitleCacheLoader {

    @Getter
    private final static Set<Title> cache;

    static {
        cache = new LinkedHashSet<>();

        handle();
    }

    protected static void handle() {
        JsonArray titles = JsonAPI.getArrayFromResource("/titles.json");

        if (titles == null || titles.size() == 0) return;

        titles.forEach(element -> {
            JsonObject json = element.getAsJsonObject();

            if (!json.has("name") || getAsString(json, "name").isEmpty() || !json.has("text") || getAsString(json, "text").isEmpty())
                throw new IllegalArgumentException("Os campos 'name' e 'text' são obrigatórios.");

            String name = getAsString(json, "name"),
                    text = getAsString(json, "text");

            ChatColor color = ChatColor.WHITE;

            String colorId = getAsString(json, "color");

            if (colorId != null && !colorId.isBlank())
                color = ChatColor.valueOf(colorId);

            GroupType group = GroupType.DEFAULT;

            if (json.has("group")) {
                GroupType find = GroupType.find(getAsString(json, "group"));

                if (find != null)
                    group = find;
            }

            List<String> aliases = new ArrayList<>();

            if (json.has("aliases")) {
                JsonArray aliasesArray = getAsArray(json, "aliases");

                if (aliasesArray != null)
                    aliasesArray.forEach(alias -> aliases.add(alias.getAsString()));
            }

            String packet = json.has("packet") ? getAsString(json, "packet") : "";

            boolean free = json.has("free") && getAsBoolean(json, "free");

            long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();

            int price = json.has("price") ? getAsInt(json, "price") : 0;

            Title title = Title.builder()
                    .name(name)
                    .text(text)
                    .color(color)
                    .group(group)
                    .aliases(aliases)
                    .packet(packet)
                    .free(free)
                    .price(price)
                    .createdAt(createdAt)
                    .build();

            cache.add(title);
        });

        cache.add(Title.empty());
    }

    public static Title find(String name) {
        return cache.stream()
                .filter(title -> title.getName().equalsIgnoreCase(name)
                        || title.getAliases().stream().anyMatch(alias -> alias.equalsIgnoreCase(name)))
                .findFirst()
                .orElse(null);
    }

    public static List<Title> find(Predicate<Title> predicate) {
        return cache.stream().filter(predicate).toList();
    }

    public static int count() {
        return cache.size();
    }

    public static List<Title> find() {
        return cache.stream().toList();
    }
}
