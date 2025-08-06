package br.lands.dev.engine.util.list;

import br.lands.dev.engine.Engine;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.logging.Level;

public class JsonAPI {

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

    public static JsonArray getArrayFromResource(JavaPlugin plugin, String resourcePath) {
        File file = new File(plugin.getDataFolder(), resourcePath);

        if (!file.exists()) {
            try (InputStream resourceStream = plugin.getResource(resourcePath)) {
                file.getParentFile().mkdirs();

                if (resourceStream != null) {
                    try (FileOutputStream outputStream = new FileOutputStream(file)) {
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = resourceStream.read(buffer)) > 0) {
                            outputStream.write(buffer, 0, length);
                        }
                    }
                } else {
                    try (FileWriter writer = new FileWriter(file)) {
                        writer.write("[]");
                    }
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Erro ao copiar/criar o arquivo JSON: " + file.getAbsolutePath(), e);
                return null;
            }
        }

        try (Reader reader = new FileReader(file)) {
            JsonElement jsonElement = Engine.getParser().parse(reader);
            return jsonElement.isJsonArray() ? jsonElement.getAsJsonArray() : new JsonArray();
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao carregar o arquivo JSON de " + file.getAbsolutePath(), e);
            return null;
        }
    }

    public static boolean updateJsonArrayFile(JavaPlugin plugin, String resourcePath, JsonArray data) {
        File file = new File(plugin.getDataFolder(), resourcePath);
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(Engine.getGson().toJson(data));
            writer.flush();
            return true;
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao atualizar o arquivo JSON: " + file.getAbsolutePath(), e);
            return false;
        }
    }

    public static boolean updateJsonArrayObject(JavaPlugin plugin, String resourcePath, int index, JsonObject newData) {
        File file = new File(plugin.getDataFolder(), resourcePath);
        if (!file.exists()) {
            plugin.getLogger().log(Level.SEVERE, "Arquivo JSON não encontrado: " + file.getAbsolutePath());
            return false;
        }

        try (Reader reader = new FileReader(file)) {
            JsonElement element = Engine.getParser().parse(reader);
            if (!element.isJsonArray()) {
                plugin.getLogger().log(Level.SEVERE, "Arquivo JSON não é um array: " + file.getAbsolutePath());
                return false;
            }

            JsonArray original = element.getAsJsonArray();
            if (index < 0 || index >= original.size()) {
                plugin.getLogger().log(Level.SEVERE, "Índice inválido: " + index + " para o arquivo: " + file.getAbsolutePath());
                return false;
            }

            JsonArray updated = new JsonArray();
            for (int i = 0; i < original.size(); i++) {
                updated.add(i == index ? newData : original.get(i));
            }

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(Engine.getGson().toJson(updated));
                writer.flush();
                return true;
            }

        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao atualizar objeto no arquivo JSON: " + file.getAbsolutePath(), e);
            return false;
        }
    }

    public static boolean removeObjectFromArray(JavaPlugin plugin, String resourcePath, int index) {
        File file = new File(plugin.getDataFolder(), resourcePath);
        if (!file.exists()) {
            plugin.getLogger().log(Level.SEVERE, "Arquivo JSON não encontrado: " + file.getAbsolutePath());
            return false;
        }

        try (Reader reader = new FileReader(file)) {
            JsonElement element = Engine.getParser().parse(reader);
            if (!element.isJsonArray()) {
                plugin.getLogger().log(Level.SEVERE, "Arquivo JSON não é um array: " + file.getAbsolutePath());
                return false;
            }

            JsonArray original = element.getAsJsonArray();
            if (index < 0 || index >= original.size()) {
                plugin.getLogger().log(Level.SEVERE, "Índice inválido: " + index + " para o arquivo: " + file.getAbsolutePath());
                return false;
            }

            JsonArray updated = new JsonArray();
            for (int i = 0; i < original.size(); i++) {
                if (i != index) updated.add(original.get(i));
            }

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(Engine.getGson().toJson(updated));
                writer.flush();
                return true;
            }

        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao remover objeto do arquivo JSON: " + file.getAbsolutePath(), e);
            return false;
        }
    }

    public static JsonObject getObjectFromResource(JavaPlugin plugin, String resourcePath) {
        File file = new File(plugin.getDataFolder(), resourcePath);

        if (!file.exists()) {
            try (InputStream resourceStream = plugin.getResource(resourcePath)) {
                file.getParentFile().mkdirs();

                if (resourceStream != null) {
                    try (FileOutputStream outputStream = new FileOutputStream(file)) {
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = resourceStream.read(buffer)) > 0) {
                            outputStream.write(buffer, 0, length);
                        }
                    }
                    plugin.getLogger().log(Level.INFO, "Arquivo copiado dos resources para: " + file.getAbsolutePath());
                } else {
                    try (FileWriter writer = new FileWriter(file)) {
                        writer.write("{}");
                    }
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Erro ao copiar/criar o arquivo JSON: " + file.getAbsolutePath(), e);
                return null;
            }
        }

        try (Reader reader = new FileReader(file)) {
            JsonElement jsonElement = Engine.getParser().parse(reader);
            return jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao carregar o arquivo JSON de " + file.getAbsolutePath(), e);
            return null;
        }
    }

    public static boolean updateJsonObjectFile(JavaPlugin plugin, String resourcePath, JsonObject data) {
        File file = new File(plugin.getDataFolder(), resourcePath);
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(Engine.getGson().toJson(data));
            writer.flush();
            return true;
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao atualizar o arquivo JSON: " + file.getAbsolutePath(), e);
            return false;
        }
    }
}