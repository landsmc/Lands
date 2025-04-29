package net.server.lands.engine.profile.metadata.tag.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;
import net.server.lands.engine.util.list.JsonLoader;
import net.server.lands.engine.util.list.TimeUtil;

import java.util.*;
import java.util.function.Predicate;
import java.util.logging.Level;

import static java.util.Arrays.asList;
import static net.server.lands.engine.util.list.JsonUtil.getAsArray;
import static net.server.lands.engine.util.list.JsonUtil.getAsString;

public class TagCacheLoader {

    @Getter
    private static final Set<TagBuilder> builders;

    static {
        builders = new LinkedHashSet<>();

        // Adicionando tags padrões
        asList(Tag.values()).forEach(tag -> addBuilder(tag.getBuilder()));

        // Adicionando tags exclusivas
        handleExclusives();
    }

    private static void handleExclusives() {
        JsonArray elements = JsonLoader.getArrayFromResource("/tags.json");
        if (elements == null) return;

        elements.forEach(element -> {
            try {
                JsonObject json = element.getAsJsonObject();

                if (!json.has("name") || json.get("name").getAsString().isEmpty()) {
                    throw new IllegalArgumentException("O campo 'name' é obrigatório e não pode estar vazio.");
                }

                String name = getAsString(json, "name"),
                        prefix = getAsString(json, "prefix"),
                        order = json.has("order") ? getAsString(json, "order") : "X",
                        colorName = getAsString(json, "color");

                ChatColor color = Arrays.stream(ChatColor.values())
                        .filter(c -> c.name().equalsIgnoreCase(colorName) || c.getName().equalsIgnoreCase(colorName))
                        .findFirst()
                        .orElse(ChatColor.WHITE);

                long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();

                List<String> aliases = new ArrayList<>();
                if (json.has("aliases")) {
                    JsonArray aliasesArray = getAsArray(json, "aliases");

                    if (aliasesArray != null)
                        aliasesArray.forEach(alias -> aliases.add(alias.getAsString()));
                }

                addBuilder(TagBuilder.exclusive(name, prefix, order, color, aliases, createdAt));
            } catch (Exception e) {
                Engine.getLogger().log(Level.SEVERE, "Erro ao tentar ler o elemento das tags!", e);
            }
        });

    }

    public static TagBuilder from(String name) {
        return from(builder -> builder.getName().equalsIgnoreCase(name) || builder.getAliases().stream().anyMatch(name::equalsIgnoreCase));
    }

    public static TagBuilder from(GroupType group) {
        return builders.stream().filter(builder -> builder.getGroup().equals(group)).findFirst().orElse(Tag.DEFAULT.getBuilder());
    }

    public static TagBuilder from(Predicate<TagBuilder> tag) {
        return builders.stream()
                .filter(tag)
                .findFirst()
                .orElse(null);
    }

    public static List<TagBuilder> getOrderedTags() {
        return builders.stream()
                .filter(tag -> !tag.getCategory().equals(TagCategory.COLORED))
                .sorted(Comparator.comparing(TagBuilder::getOrder, String.CASE_INSENSITIVE_ORDER).reversed())
                .toList();
    }

    public static void addBuilder(TagBuilder... builderList) {
        for (TagBuilder builder : builderList) {
            if (hasBuilder(builder.getName())) {
                throw new IllegalArgumentException("Erro ao adicionar a tag " + builder.getName() + ". Tag já existente!");
            }

            builders.add(builder);
        }
    }

    public static boolean hasBuilder(String name) {
        return from(name) != null;
    }
}
