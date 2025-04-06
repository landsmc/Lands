package net.server.lands.engine.api.skin.texture;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SkinTexture {

    private final String value;
    private final String signature;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof SkinTexture other)) return false;

        return value.equals(other.getValue()) && signature.equals(other.getSignature());
    }
}
