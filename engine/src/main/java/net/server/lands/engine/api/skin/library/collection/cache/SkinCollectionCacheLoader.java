package net.server.lands.engine.api.skin.library.collection.cache;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.api.skin.enums.SkinGender;
import net.server.lands.engine.api.skin.library.SkinLibrary;
import net.server.lands.engine.api.skin.library.collection.SkinCollection;
import net.server.lands.engine.util.list.JsonLoader;
import net.server.lands.engine.util.list.TimeUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static net.server.lands.engine.util.list.JsonUtil.getAsString;

public class SkinCollectionCacheLoader {

    @Getter
    private final static Set<SkinCollection> collections = ConcurrentHashMap.newKeySet();

    static {
        handle();
    }

    private static void handle() {
        JsonArray collectionsArray = JsonLoader.getArrayFromResource("/skins_collections.json");

        if (collectionsArray == null || collectionsArray.size() == 0) return;

        collectionsArray.forEach(element -> {
            try {
                JsonObject json = element.getAsJsonObject();

                if (!json.has("name") || getAsString(json, "name").isEmpty())
                    throw new IllegalArgumentException("O campo 'name' não pode ser nulo.");

                String name = getAsString(json, "name");

                String colorName = getAsString(json, "color");

                ChatColor color = Arrays.stream(ChatColor.values())
                        .filter(c -> c.name().equalsIgnoreCase(colorName) || c.getName().equalsIgnoreCase(colorName))
                        .findFirst()
                        .orElse(ChatColor.WHITE);

                long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();

                List<SkinLibrary> skins = new ArrayList<>();

                if (json.has("skins")) {
                    JsonArray jsonSkins = json.getAsJsonArray("skins");

                    jsonSkins.forEach(skinElement -> {
                        SkinLibrary skin = handleSkinByJson(skinElement.getAsJsonObject());

                        skins.add(skin);
                    });
                }

                SkinCollection collection = SkinCollection.builder()
                        .name(name)
                        .color(color)
                        .createdAt(createdAt)
                        .skins(skins)
                        .build();

                collections.add(collection);
            } catch (Exception e) {
                Engine.getLogger().log(Level.SEVERE, "[SkinCollection] Erro ao tentar acessar elemento!", e);
            }
        });
    }

    protected static SkinLibrary handleSkinByJson(JsonObject json) {
        if (!json.has("name") || getAsString(json, "name").isEmpty()
                || !json.has("value") || !json.has("signature")
                || getAsString(json, "value").isEmpty() || getAsString(json, "signature").isEmpty()) {
            throw new IllegalArgumentException("Os campos 'name', 'value' e 'signature' são obrigatórios.");
        }

        String name = getAsString(json, "name");

        SkinGender gender = Optional.ofNullable(getAsString(json, "gender"))
                .map(SkinGender::fromName)
                .orElse(SkinGender.UNISSEX);

        String value = getAsString(json, "value"),
                signature = getAsString(json, "signature");

        long createdAt = json.has("createdAt") ? TimeUtil.convertCreatedAt(getAsString(json, "createdAt")) : System.currentTimeMillis();

        return new SkinLibrary(gender, name, createdAt, value, signature);
    }

    public static List<SkinLibrary> getAllSkins() {
        return collections.stream()
                .flatMap(collection -> collection.getSkins().stream())
                .collect(Collectors.toList());
    }

    public static Skin getRandomSkin() {
        SkinLibrary library = getAllSkins().get(Engine.getRandom().nextInt(getAllSkins().size()));

        return new Skin(library.getCategory(), library.getId(), library.getName(), library.getTexture());
    }

    public static SkinCollection getRandomCollection() {
        List<SkinCollection> list = new ArrayList<>(collections);

        return list.get(Engine.getRandom().nextInt(list.size()));
    }
}
