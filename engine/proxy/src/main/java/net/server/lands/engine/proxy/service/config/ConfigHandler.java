package net.server.lands.engine.proxy.service.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.server.lands.engine.Engine;
import net.server.lands.engine.proxy.ProxyEngine;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class ConfigHandler {

    public static final String MOTD_HEADER_KEY = "motd_header",
            MOTD_FOOTERS_KEY = "motd_footers";

    public static JsonObject handle(ProxyEngine engine) {
        File configFile = new File(engine.getDataFolder(), "config.json");

        if (!configFile.getParentFile().exists()) {
            configFile.getParentFile().mkdirs();
        }

        if (!configFile.exists()) {
            try (InputStream input = ProxyEngine.class.getResourceAsStream("/config.json")) {

                if (input == null) {
                    throw new FileNotFoundException("Arquivo de recurso não encontrado.");
                }

                Files.copy(input, configFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        try (Reader reader = new FileReader(configFile)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean reload() {
        JsonObject data = handle(ProxyEngine.getInstance());

        if (data != null) {
            ProxyEngine.getInstance().setConfig(data);
            return true;
        }

        Engine.getLogger().warning("[Reload/Config] Erro ao tentar reiniciar as configurações.");
        return false;
    }
}
