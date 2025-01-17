package net.minecraft.nord.pylon.api.skin.library;

import lombok.Getter;
import net.minecraft.nord.pylon.api.skin.Skin;
import net.minecraft.nord.pylon.api.skin.enums.SkinCategory;
import net.minecraft.nord.pylon.api.skin.enums.SkinGender;
import net.minecraft.nord.pylon.api.skin.texture.SkinTexture;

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
