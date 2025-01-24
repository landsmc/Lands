package br.minecraft.nord.engine.api.skin.texture;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import br.minecraft.nord.engine.Engine;
import org.json.JSONException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.logging.Level;

@Getter
@AllArgsConstructor
public class SkinTexture {

    private final String value, signature;

    @Override
    public boolean equals(Object textureObj) {
        if (this == textureObj) return true;
        if (textureObj == null || getClass() != textureObj.getClass()) return false;

        SkinTexture texture = (SkinTexture) textureObj;

        try {
            String ownValue = extract(value), otherValue = extract(texture.getValue());

            return ownValue.equalsIgnoreCase(otherValue);
        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "Não foi possível verificar a igualdade das skins!", e);
            return false;
        }
    }

    private String extract(String base64Value) throws IllegalArgumentException {
        try {
            String decodedJson = new String(Base64.getDecoder().decode(base64Value.trim()), StandardCharsets.UTF_8);

            JsonObject json = Engine.getGson().fromJson(decodedJson, JsonObject.class);

            return json.getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
        } catch (JSONException e) {
            throw new IllegalArgumentException("Formato inválido de JSON no valor Base64: " + base64Value, e);
        }
    }
}
