package net.minecraft.nord.hub.architect.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.minecraft.nord.hub.architect.Architect;
import net.minecraft.nord.pylon.server.enums.ServerType;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class ArchitectLoader {

    private Architect architect;

    private static final Map<ServerType, Class<? extends Architect>> architectMap = new HashMap<>();

    static {
        architectMap.put(ServerType.HUB, MainArchitect.class);
    }

    public ArchitectLoader(JavaPlugin plugin) {
        File configFile = new File(plugin.getDataFolder(), "config.json");

        Lands.getLogger().info("Iniciando configuração...");

        List<SignedLocation> locationList = new ArrayList<>();

        try {
            if (!configFile.exists()) {
                Lands.getLogger().warning("O arquivo config.json não foi encontrado. Gerando um padrão...");

                plugin.getDataFolder().mkdirs();

                InputStream configStream = plugin.getResource("config.json");

                if (configStream != null) {
                    Files.copy(configStream, configFile.toPath());

                    Lands.getLogger().info("O arquivo config.json foi gerado na pasta do plug-in.");
                } else {
                    Lands.getLogger().severe("Não foi possível encontrar o arquivo config.json.");

                    Bukkit.shutdown();
                    return;
                }
            }

            JsonObject json = Lands.PARSER.parse(new FileReader(configFile)).getAsJsonObject();

            ServerType server = ServerType.of(json.get("server").getAsString());

            if (server == null) {
                server = ServerType.HUB;

                Lands.getLogger().warning("Nenhum servidor encontrado, definindo padrão...");
            }

            JsonArray locations = json.getAsJsonArray("locations");

            for (JsonElement location : locations) {
                SignedLocation signed = getSignedLocation(location);

                locationList.add(signed);
            }

            Class<? extends Architect> architectClass = architectMap.get(server);

            if (architectClass != null) {
                // Instancia o Architect com base no ServerType
                Architect architect = architectClass.newInstance();

                architect.getLocations().addAll(locationList);

                this.architect = architect;
            } else {
                throw new IllegalArgumentException("Nenhum Architect registrado para o tipo de servidor: " + server);
            }

            Lands.getLogger().info("Configuração estabelecida com sucesso.");
        } catch (Exception e) {
            Lands.getLogger().severe("Erro ao carregar o arquivo config.json: " + e.getMessage());

            e.printStackTrace();
        }
    }
}