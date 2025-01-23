package br.minecraft.nord.pylon.api.skin.library;

import lombok.Getter;
import br.minecraft.nord.pylon.api.skin.Skin;
import br.minecraft.nord.pylon.api.skin.enums.SkinCategory;
import br.minecraft.nord.pylon.api.skin.enums.SkinGender;
import br.minecraft.nord.pylon.api.skin.texture.SkinTexture;

import java.util.UUID;

@Getter
public class SkinLibrary extends Skin {

    private final SkinGender gender;

    private final long createdAt;

    public SkinLibrary(SkinGender gender, String name, String value, String signature) {
        this(gender, name, value, signature, System.currentTimeMillis());
    }

    public SkinLibrary(SkinGender gender, String name, String value, String signature, long createdAt) {
        super(SkinCategory.LIBRARY, UUID.randomUUID(), name, new SkinTexture(value, signature));

        this.gender = gender;
        this.createdAt = createdAt;
    }
}
