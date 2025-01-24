package br.minecraft.nord.engine.profile.metadata.tag.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.profile.metadata.tag.Tag;
import br.minecraft.nord.engine.profile.metadata.tag.builder.TagBuilder;
import br.minecraft.nord.engine.util.list.TimeUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.logging.Level;

import static java.util.Arrays.asList;

public class TagCacheLoader {

    @Getter
    private static final Set<TagBuilder> builders = new HashSet<>();

    public static void handle() {
        // Adicionando tags padrões
        asList(Tag.values()).forEach(tag -> addBuilder(tag.getBuilder()));

        // Adicionando tags exclusivas
        handleExclusives();
    }

    private static void handleExclusives() {
        try (InputStream input = Engine.class.getResourceAsStream("/tags.json")) {

            if (input == null) return;

            JsonArray elements = Engine.getParser().parse(new InputStreamReader(input)).getAsJsonArray();

            if (elements == null || elements.size() == 0) return;

            elements.forEach(element -> {
                try {
                    JsonObject json = element.getAsJsonObject();

                    if (!json.has("name") || json.get("name").getAsString().isEmpty()) {
                        throw new IllegalArgumentException("O campo 'name' é obrigatório e não pode estar vazio.");
                    }

                    String name = json.get("name").getAsString(),
                            prefix = json.get("prefix").getAsString(),
                            order = json.has("order") ? json.get("order").getAsString() : "X";

                    ChatColor color;
                    try {
                        color = json.has("color") ? ChatColor.valueOf(json.get("color").getAsString()) : ChatColor.WHITE;
                    } catch (IllegalArgumentException e) {
                        color = ChatColor.WHITE;
                        Engine.getLogger().log(Level.WARNING, "Cor inválida para tag: " + json.get("color"));
                    }

                    long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(json.get("createdAt").getAsString()) : System.currentTimeMillis();

                    List<String> aliases = new ArrayList<>();

                    if (json.has("aliases")) {
                        JsonArray aliasesList = json.get("aliases").getAsJsonArray();

                        aliasesList.forEach(alias -> aliases.add(alias.getAsString()));
                    }

                    addBuilder(TagBuilder.exclusive(name, prefix, order, color, aliases, createdAt));
                } catch (Exception e) {
                    Engine.getLogger().log(Level.SEVERE, "Erro ao tentar ler elemento das tags!", e);
                }
            });

        } catch (IOException e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao tentar acessar arquivo \"tags.json\".", e);
        }

    }

    public static TagBuilder from(String name) {
        return from(builder -> builder.getName().equalsIgnoreCase(name) || builder.getAliases().stream().anyMatch(name::equalsIgnoreCase));
    }

    public static TagBuilder from(Predicate<TagBuilder> tag) {
        return builders.stream()
                .filter(tag)
                .findFirst()
                .orElse(null);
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
