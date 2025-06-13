package br.lands.dev.engine.api.title.cache;

import br.lands.dev.engine.api.medal.Medal;
import br.lands.dev.engine.api.title.render.TitleRender;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.DateUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.util.list.JsonAPI;
import br.lands.dev.engine.util.list.TimeUtil;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.function.Predicate;

import static br.lands.dev.engine.util.list.JsonUtil.*;

public class TitleCacheLoader {

    @Getter
    private final static Set<Title> cache;

    private final static Map<String, TitleRender> renders;

    static {
        cache = new LinkedHashSet<>();

        renders = new HashMap<>();

        handleTitles();
        handleRenders();
    }

    protected static void handleTitles() {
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

            boolean free = json.has("free") && getAsBoolean(json, "free"),
                    updatable = json.has("updatable") && getAsBoolean(json, "updatable");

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
                    .updatable(updatable)
                    .price(price)
                    .createdAt(createdAt)
                    .build();

            cache.add(title);
        });

        cache.add(Title.empty());
    }

    private static void handleRenders() {

        renders.put("ping", (account, title) -> {

            Player player = account.player();

            String text = title.getText();

            if (player != null)
                text = text.replace("{ping}", Util.formatNumber(player.spigot().getPing()) + "ms");

            return text;
        });

        renders.put("membro", (account, title) -> title.getText().replace("{date}",
                DateUtil.getSimpleDate(account.getCreatedAt())));

        renders.put("medalha", (account, title) -> {
            Medal medal = account.getMedal();

            String text = title.getText();

            return text.replace("{medal}", medal.isNone() ? "§fNenhuma" : medal.getColoredSymbol());
        });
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

    public static TitleRender getRender(String name) {
        return renders.get(name.toLowerCase());
    }
}
