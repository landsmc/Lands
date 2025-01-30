package br.com.nord.engine.api.skin.library;

import br.com.nord.engine.api.skin.enums.SkinCollection;
import lombok.Getter;
import br.com.nord.engine.api.skin.Skin;
import br.com.nord.engine.api.skin.enums.SkinCategory;
import br.com.nord.engine.api.skin.enums.SkinGender;
import br.com.nord.engine.api.skin.texture.SkinTexture;

import java.util.Arrays;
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
        return Arrays.stream(SkinCollection.values())
                .filter(collection -> !collection.getSkinList().isEmpty()
                        && collection.getSkinList().stream().anyMatch(skin -> skin.getTexture().equals(getTexture())))
                .findFirst()
                .orElse(SkinCollection.values()[0]);
    }
}
