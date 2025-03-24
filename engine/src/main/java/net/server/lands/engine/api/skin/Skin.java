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

    public static Skin unknown() {
        return new Skin(SkinCategory.CUSTOM, UUID.randomUUID(), "Unknown",
                new SkinTexture("ewogICJ0aW1lc3RhbXAiIDogMTU5ODUzOTYwMTgxNywKICAicHJvZmlsZUlkIiA6ICI5MThhMDI5NTU5ZGQ0Y2U2YjE2ZjdhNWQ1M2VmYjQxMiIsCiAgInByb2ZpbGVOYW1lIiA6ICJCZWV2ZWxvcGVyIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzJiNzhmODZkNTdhZjQ1ZTA2ODQyN2NlNzUwZGRiYTdmM2ZmYmRiMmZlMTgxM2Y0MTY5NGE4N2NmOWFlZmU3MjYiCiAgICB9CiAgfQp9",
                        "jQ/uFhYLSpDIdJmtyyq1vMWw9RDV+fxiREuG16bbODYSrGWNn5uPbGToAcKbhx3hBsZAbHpo/Tpr1/pMRQQy6H1MeICHmKohSXm/cbnf9lVSztxZfhu7+iMvqNzE1nAP7LMCF2hr+A6USOXsMldsIhtoR/g7x8ikQmWsNPfBb2VYFguhBHlk/nJYtYyjm7QC5TTeIja7OLv6MWzCTSZlMsEXzpJ6WHRoj6V0p5Z9sEihewhkMerYBOGFMlSxTDkD6wSinOxp3mkvcrEjHEDifrNx6QeiHcvq8DDrDdKgtYkIb3aCqXEz9GrOBxl2gVkd5b3XfTLYHGT5AaYaI1gXRG5TMSjAvmNysAheDK6xGQohPzmwyHanf9TgcmeX2FiqZaO6rgN98sgzqYBKdeV5MNoWbB3etK0OFXDBgvWTymtzc1tqq6B3XxQLNNqEwzKYrlF75Xs+Qj5y1OsqvKTDrY67NN5mWQz86BtFPhbIoG9kl6/QmlXwsY0qllwVGETT+pUq4hof4eHt5skx9ZbSJ6w3NwIzGP3rEl5XKMUPbCvmbW6E3w+UpAtDna0NqJnF1s8yD9N7Eo4fSPHPAUrwNbCpjQs1dmzTR8wltqpODbUs67ubLpz26reFO4Uf2EFwyRslaeYNU48wgYWxrYvf1iTxQooIZwbC62Jmdim9ABY="));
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
