package net.minecraft.nord.pylon.api.skin;

import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.api.skin.enums.SkinCategory;
import net.minecraft.nord.pylon.api.skin.enums.SkinCollection;
import org.json.JSONException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.logging.Level;

@Getter
@RequiredArgsConstructor
public class Skin {

    private final SkinCategory category;

    private final UUID id;
    private final String name;

    private final String value, signature;

    public static Skin random() {
        return SkinCollection.getRandomSkin();
    }

    @Override
    public boolean equals(Object skinObj) {
        if (this == skinObj) return true;
        if (skinObj == null || getClass() != skinObj.getClass()) return false;

        Skin otherSkin = (Skin) skinObj;

        try {
            String thisTextureUrl = extractTextureUrl(this.value);
            String otherTextureUrl = extractTextureUrl(otherSkin.value);

            return thisTextureUrl.equalsIgnoreCase(otherTextureUrl);
        } catch (Exception e) {
            Pylon.getLogger().log(Level.WARNING, "Não foi possível verificar a igualdade das skins!", e);
            return false;
        }
    }

    private String extractTextureUrl(String base64Value) throws IllegalArgumentException {
        try {
            String decodedJson = new String(Base64.getDecoder().decode(base64Value.trim()), StandardCharsets.UTF_8);

            JsonObject json = Pylon.getGson().fromJson(decodedJson, JsonObject.class);

            return json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
        } catch (JSONException e) {
            throw new IllegalArgumentException("Formato inválido de JSON no valor Base64: " + base64Value, e);
        }
    }

    public boolean isValid() {
        return !value.isEmpty() && !signature.isEmpty() && !name.isEmpty();
    }
}
