package net.server.lands.engine.api.clan.metadata.tag.cache;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.util.list.TimeUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;

public class ClanTagCacheLoader {

    @Getter
    private final static Set<ClanTagBuilder> cache;

    static {
        cache = new HashSet<>();

        handle();
    }

    private static void handle() {
        try (InputStream input = Engine.class.getResourceAsStream("/clan_tags.json")) {
            if (input == null) return;

            JsonArray elements = Engine.getParser().parse(new InputStreamReader(input)).getAsJsonArray();

            if (elements == null || elements.size() == 0) return;

            elements.forEach(element -> {
                try {
                    JsonObject json = element.getAsJsonObject();

                    if ((!json.has("name") || json.get("name").getAsString().isEmpty())
                            || (!json.has("color") || json.get("color").getAsString().isEmpty())) {
                        throw new IllegalArgumentException("Os campos 'name' e 'color' são obrigatórios e não podem estar vázios.");
                    }

                    String name = json.get("name").getAsString();

                    ChatColor color;
                    try {
                        color = json.has("color") ? ChatColor.valueOf(json.get("color").getAsString()) : ChatColor.WHITE;
                    } catch (IllegalArgumentException e) {
                        color = ChatColor.WHITE;
                        Engine.getLogger().log(Level.WARNING, "Cor inválida para tag: " + json.get("color"));
                    }

                    GroupType group = json.has("group")
                            ? GroupType.fromName(json.get("group").getAsString())
                            : GroupType.DEFAULT;

                    if (group == null)
                        group = GroupType.DEFAULT;

                    long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(json.get("createdAt").getAsString()) : System.currentTimeMillis();

                    cache.add(ClanTagBuilder.builder()
                            .name(name)
                            .color(color)
                            .group(group)
                            .createdAt(createdAt)
                            .build());

                } catch (Exception e) {
                    Engine.getLogger().log(Level.SEVERE, "[ClanTag] Erro ao tentar ler o elemento " + element.getAsString(), e);
                }
            });
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "[ClanTag] Erro ao tentar lidar com as tags...", e);
        }
    }
}
