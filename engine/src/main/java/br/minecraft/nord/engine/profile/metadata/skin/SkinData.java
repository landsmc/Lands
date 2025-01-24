package br.minecraft.nord.engine.profile.metadata.skin;

import lombok.Getter;
import lombok.Setter;
import br.minecraft.nord.engine.api.skin.Skin;

@Getter
@Setter
public class SkinData {

    private Skin last = Skin.random(), skin;

    private long updatedAt = System.currentTimeMillis();

    public void change(Skin skin) {
        this.last = getSkin() != null ? getSkin() : skin;
        this.skin = skin;

        this.updatedAt = System.currentTimeMillis();
    }
}
