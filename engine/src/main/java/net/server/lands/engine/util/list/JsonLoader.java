package net.server.lands.engine.util.list;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.server.lands.engine.Engine;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.logging.Level;

public class JsonLoader {

    public static JsonArray getArrayFromResource(String resourcePath) {
        try (InputStream input = Engine.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                Engine.getLogger().log(Level.SEVERE, "Arquivo não encontrado: " + resourcePath);
                return null;
            }

            JsonElement jsonElement = Engine.getParser().parse(new InputStreamReader(input));

            return jsonElement.isJsonArray() ? jsonElement.getAsJsonArray() : null;

        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao tentar carregar o arquivo JSON de " + resourcePath, e);
            return null;
        }
    }

    public static JsonObject getObjectFromResource(String resourcePath) {
        try (InputStream input = Engine.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                Engine.getLogger().log(Level.SEVERE, "Arquivo não encontrado: " + resourcePath);
                return null;
            }

            JsonElement jsonElement = Engine.getParser().parse(new InputStreamReader(input));

            return jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : null;

        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao tentar carregar o arquivo JSON de " + resourcePath, e);
            return null;
        }
    }
}
