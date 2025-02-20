package net.server.lands.engine.api.title.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.server.lands.engine.api.title.Title;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.util.list.JsonLoader;
import net.server.lands.engine.util.list.TimeUtil;

import java.util.LinkedHashSet;
import java.util.Set;

import static net.server.lands.engine.util.list.JsonUtil.*;

public class TitleCacheLoader {

    @Getter
    private final static Set<Title> cache;

    static {
        cache = new LinkedHashSet<>();

        handle();
    }

    protected static void handle() {
        JsonArray titles = JsonLoader.getArrayFromResource("/titles.json");

        if (titles == null || titles.size() == 0) return;

        titles.forEach(element -> {
            JsonObject json = element.getAsJsonObject();

            if (!json.has("name") || getAsString(json, "name").isEmpty() || !json.has("text") || getAsString(json, "text").isEmpty())
                throw new IllegalArgumentException("Os campos 'name' e 'text' são obrigatórios.");

            String name = getAsString(json, "name"),
                    text = getAsString(json, "text");

            GroupType group = GroupType.DEFAULT;

            if (json.has("group")) {
                GroupType find = GroupType.fromName(getAsString(json, "group"));

                if (find != null)
                    group = find;
            }

            String packet = json.has("packet") ? getAsString(json, "packet") : "";

            boolean free = json.has("free") && getAsBoolean(json, "free");

            long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();

            int price = json.has("price") ? getAsInt(json, "price") : 0;

            Title title = Title.builder()
                    .name(name)
                    .text(text)
                    .group(group)
                    .packet(packet)
                    .free(free)
                    .price(price)
                    .createdAt(createdAt)
                    .build();

            cache.add(title);
        });
    }

    public static Title fromName(String name) {
        return cache.stream().filter(title -> title.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }
}
