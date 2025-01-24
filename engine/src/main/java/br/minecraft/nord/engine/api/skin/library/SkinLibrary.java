package br.minecraft.nord.engine.api.skin.library;

import lombok.Getter;
import br.minecraft.nord.engine.api.skin.Skin;
import br.minecraft.nord.engine.api.skin.enums.SkinCategory;
import br.minecraft.nord.engine.api.skin.enums.SkinGender;
import br.minecraft.nord.engine.api.skin.texture.SkinTexture;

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
}
