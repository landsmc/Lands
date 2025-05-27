package br.lands.dev.engine.api.skin.library;

import lombok.Getter;
import br.lands.dev.engine.api.skin.Skin;
import br.lands.dev.engine.api.skin.enums.SkinCategory;
import br.lands.dev.engine.api.skin.enums.SkinGender;
import br.lands.dev.engine.api.skin.library.collection.SkinCollection;
import br.lands.dev.engine.api.skin.library.collection.cache.SkinCollectionCacheLoader;
import br.lands.dev.engine.api.skin.texture.SkinTexture;

import java.util.UUID;

@Getter
public class SkinLibrary extends Skin {

    private final SkinGender gender;

    private final long createdAt;

    public SkinLibrary(SkinGender gender, String name, String value, String signature) {
        this(gender, name, System.currentTimeMillis(), value, signature);
    }

    public SkinLibrary(SkinGender gender, String name, long createdAt, String value, String signature) {
        super(SkinCategory.LIBRARY, UUID.randomUUID(), name, new SkinTexture(value, signature));

        this.gender = gender;

        this.createdAt = createdAt;
    }

    public SkinCollection getCollection() {
        return SkinCollectionCacheLoader.getCollections()
                .stream()
                .filter(collection -> !collection.getSkins().isEmpty()
                        && collection.getSkins().stream().anyMatch(skin -> skin.getTexture().equals(getTexture())))
                .findFirst()
                .orElse(SkinCollectionCacheLoader.getRandomCollection());
    }

    public boolean hasCollection(SkinCollection collection) {
        return getCollection().getName().equalsIgnoreCase(collection.getName());
    }
}
