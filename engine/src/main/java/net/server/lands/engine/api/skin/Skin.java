package net.server.lands.engine.api.skin;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.api.skin.enums.SkinCategory;
import net.server.lands.engine.api.skin.library.collection.cache.SkinCollectionCacheLoader;
import net.server.lands.engine.api.skin.texture.SkinTexture;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Skin {

    private final SkinCategory category;

    private final UUID id;
    private final String name;

    private final SkinTexture texture;

    public static Skin random() {
        return SkinCollectionCacheLoader.getRandomSkin();
    }

    public String getValue() {
        return texture.getValue();
    }

    public String getSignature() {
        return texture.getSignature();
    }

    @Override
    public boolean equals(Object skinObj) {
        if (this == skinObj) return true;
        if (skinObj == null || getClass() != skinObj.getClass()) return false;

        Skin otherSkin = (Skin) skinObj;

        return id.equals(otherSkin.getId()) && texture.equals(otherSkin.getTexture());
    }

    public boolean isValid() {
        return texture != null && !name.isEmpty();
    }
}
