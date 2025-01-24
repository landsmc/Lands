package br.minecraft.nord.hub.architect.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import br.minecraft.nord.hub.Hub;
import br.minecraft.nord.hub.architect.Architect;
import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.arcade.room.map.location.SignedLocation;
import br.minecraft.nord.engine.server.enums.ServerType;
import br.minecraft.nord.engine.util.list.loader.ClassLoader;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.logging.Level;

import static br.minecraft.nord.engine.util.list.bukkit.MapUtil.getSignedLocation;

@Getter
public class ArchitectLoader {

    private Architect architect;

    private static final Set<Architect> architects = new HashSet<>();

    static {
        for (Class<?> architectClass : ClassLoader.getClassesForPackage(Hub.getInstance(), Constant.SOURCE_DIR + ".hub.architect.type")) {
            if (Architect.class.isAssignableFrom(architectClass)) {
                try {
                    Architect architect = (Architect) architectClass.newInstance();

                    architects.add(architect);
                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "Erro ao tentar registrar a arquitetura " + architectClass.getSimpleName(), e);
                }
            }
        }
    }

    public ArchitectLoader(JavaPlugin plugin) {
        File configFile = new File(plugin.getDataFolder(), "config.json");

        Engine.getLogger().info("Iniciando configuração...");

        List<SignedLocation> locationList = new ArrayList<>();

        try {
            if (!configFile.exists()) {
                Engine.getLogger().warning("O arquivo config.json não foi encontrado. Gerando um padrão...");

                plugin.getDataFolder().mkdirs();

                InputStream configStream = plugin.getResource("config.json");

                if (configStream != null) {
                    Files.copy(configStream, configFile.toPath());

                    Engine.getLogger().info("O arquivo config.json foi gerado na pasta do plug-in.");
                } else {
                    Engine.getLogger().severe("Não foi possível encontrar o arquivo config.json.");

                    Bukkit.shutdown();
                    return;
                }
            }

            JsonObject json = Engine.getParser().parse(new FileReader(configFile)).getAsJsonObject();

            ServerType server = ServerType.fromName(json.get("server").getAsString());

            if (server == null) {
                server = ServerType.HUB;

                Engine.getLogger().warning("Nenhum servidor encontrado, definindo padrão...");
            }

            JsonArray locations = json.getAsJsonArray("locations");

            for (JsonElement location : locations) {
                SignedLocation signed = getSignedLocation(location);

                locationList.add(signed);
            }

            Architect architect = fromServer(server);

            if (architect != null) {
                architect.getLocations().addAll(locationList);

                this.architect = architect;
            } else {
                throw new IllegalArgumentException("Erro ao registrar a arquitetura. A arquitetura " + server + " não foi encontrada!");
            }

            Engine.getLogger().info("Configuração estabelecida com sucesso.");
        } catch (Exception e) {
            Engine.getLogger().severe("Erro ao carregar o arquivo config.json: " + e.getMessage());

            e.printStackTrace();
        }
    }

    public static Architect fromServer(ServerType server) {
        return architects.stream()
                .filter(search -> search.getServer().equals(server))
                .findFirst()
                .orElse(null);
    }
}