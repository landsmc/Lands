package br.lands.dev.engine.api.arcade.slime;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.grinderwolf.swm.api.exceptions.*;
import com.grinderwolf.swm.api.loaders.SlimeLoader;
import com.grinderwolf.swm.api.world.SlimeWorld;
import com.grinderwolf.swm.api.world.properties.SlimeProperties;
import com.grinderwolf.swm.api.world.properties.SlimePropertyMap;
import com.grinderwolf.swm.nms.CraftSlimeWorld;
import com.grinderwolf.swm.nms.SlimeNMS;
import com.grinderwolf.swm.nms.v1_8_R3.v1_8_R3SlimeNMS;
import com.grinderwolf.swm.plugin.SWMPlugin;
import com.grinderwolf.swm.plugin.config.ConfigManager;
import com.grinderwolf.swm.plugin.config.WorldData;
import com.grinderwolf.swm.plugin.config.WorldsConfig;
import com.grinderwolf.swm.plugin.loaders.LoaderUtils;
import com.grinderwolf.swm.plugin.log.Logging;
import lombok.SneakyThrows;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.util.list.FileUtil;
import br.lands.dev.engine.util.list.Validator;
import br.lands.dev.engine.util.list.WorldUtil;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;

public class SlimeWorldApi {

    private static final Map<String, SlimeWorld> templateCache = new ConcurrentHashMap<>();
    private static final ExecutorService worldGeneratorService =
            Executors.newSingleThreadExecutor(new ThreadFactoryBuilder()
                    .setNameFormat("Arcade Worlds").setDaemon(true).build());

    public static void cloneWorldFromTemplate(SWMPlugin plugin, String templateWorld, String worldName) {
        cloneWorldFromTemplate(plugin, templateWorld, worldName, () -> {
        });
    }

    public static void cloneWorldFromTemplate(SWMPlugin plugin, String template, String name, SlimeAction afterGenerate) {
        SlimeLoader loader = plugin.getLoader(Constant.SLIME_FILE_LOADER);

        if (loader == null) {
            plugin.getLogger().info("Loader \"" + Constant.SLIME_FILE_LOADER + "\" não encontrado.");
            return;
        }

        WorldsConfig config = ConfigManager.getWorldConfig();

        WorldData worldData = config.getWorlds().get(template);

        if (worldData == null) {
            plugin.getLogger().info("Mundo \"" + template + "\" não encontrado.");
            return;
        }

        if (template.equalsIgnoreCase(name)) {
            plugin.getLogger().info("Os mundos não podem ter os nomes iguais. (" + template + "/" + name + ")");
            return;
        }

        // Gerar mundo
        plugin.getLogger().info("Gerando mundo \"" + name + "\" de \"" + template + "\"...");

        generateWorld(plugin, loader, template, name, afterGenerate, 3); // Tente gerar o mundo até 3 vezes
    }

    private static void generateWorld(SWMPlugin plugin, SlimeLoader loader, String template, String name, SlimeAction afterGenerate, int attempts) {
        if (attempts <= 0) {
            plugin.getLogger().info("Não foi possível gerar o mundo \"" + name + "\" após " + attempts + " tentativas.");
            return;
        }

        try {
            Instant start = Instant.now();

            /* Configurando Mapa */
            SlimeWorld templateWorld = templateCache.get(template);

            if (templateWorld == null) {
                // Configurando propriedades
                SlimePropertyMap properties = new SlimePropertyMap();

                properties.setString(SlimeProperties.WORLD_TYPE, "flat");
                properties.setString(SlimeProperties.DIFFICULTY, "normal");

                properties.setBoolean(SlimeProperties.ALLOW_ANIMALS, false);
                properties.setBoolean(SlimeProperties.ALLOW_MONSTERS, false);

                templateWorld = plugin.loadWorld(loader, template, true, properties);

                if (templateWorld == null) {
                    plugin.getLogger().info("O template \"" + template + "\" não foi encontrado.");
                    return;
                }

                templateCache.put(template, templateWorld);
            }

            SlimeWorld slimeWorld = templateWorld.clone(name, loader);

            Bukkit.getScheduler().runTask(plugin, () -> {
                try {
                    plugin.generateWorld(slimeWorld);

                    World bukkitWorld = Bukkit.getWorld(slimeWorld.getName());

                    if (bukkitWorld != null) {
                        // Verifica se o mundo foi carregado com sucesso
                        if (bukkitWorld.getBlockAt(0, 0, 0) != null) { // Verifica se o bloco (0, 0, 0) existe
                            // Localizações estão consistentes, execute a ação
                            WorldUtil.setup(bukkitWorld);

                            afterGenerate.run();

                            plugin.getLogger().info("Mundo \"" + name + "\" carregado e gerado em "
                                    + Duration.between(start, Instant.now()).toMillis() + "ms.");
                        } else {
                            plugin.getLogger().info("Não foi possível executar a ação do mundo " + name);
                            generateWorld(plugin, loader, template, name, afterGenerate, attempts - 1); // Tente novamente
                        }
                    } else {
                        plugin.getLogger().info("Não foi possível executar a ação do mundo " + name);
                        generateWorld(plugin, loader, template, name, afterGenerate, attempts - 1); // Tente novamente
                    }

                } catch (Exception e) {
                    plugin.getLogger().log(Level.WARNING, "Não foi possível gerar o mundo \"" + name + "\" (1x)", e);
                    generateWorld(plugin, loader, template, name, afterGenerate, attempts - 1); // Tente novamente
                }
            });
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "Não foi possível gerar o mundo \"" + name + "\" (2x)", e);
            generateWorld(plugin, loader, template, name, afterGenerate, attempts - 1); // Tente novamente
        }
    }

    public static void generateWorld(SlimeNMS nms, SlimeWorld world, boolean async) {
        Objects.requireNonNull(world, "SlimeWorld cannot be null");

        if (!world.isReadOnly() && !world.isLocked()) {
            throw new IllegalArgumentException("This world cannot be loaded, as it has not been locked.");
        }

        if (async) {
            worldGeneratorService.submit(() -> {
                Object nmsWorld = nms.createNMSWorld(world);
                Bukkit.getScheduler().runTask(Engine.getJavaPlugin(), () -> nms.addWorldToServerList(nmsWorld));
            });
        } else {
            nms.generateWorld(world);
        }
    }

    public interface SlimeActionEmpty {
        void run(World world);
    }

    public static void createEmptyWorld(SWMPlugin plugin, String worldName, SlimeActionEmpty afterGenerate) {

        SlimeLoader loader = plugin.getLoader(Constant.SLIME_FILE_LOADER);
        if (loader == null) {
            plugin.getLogger().warning("Loader \"" + Constant.SLIME_FILE_LOADER + "\" não encontrado.");
            return;
        }

        try {
            SlimePropertyMap props = new SlimePropertyMap();

            props.setBoolean(SlimeProperties.ALLOW_MONSTERS, false);
            props.setBoolean(SlimeProperties.ALLOW_ANIMALS, false);
            props.setString(SlimeProperties.DIFFICULTY, "normal");

            SlimeWorld slimeWorld = plugin.createEmptyWorld(loader, worldName, false, props);

            plugin.generateWorld(slimeWorld);

            World bukkitWorld = Bukkit.getWorld(worldName);
            if (bukkitWorld == null) {
                plugin.getLogger().warning("Falha ao carregar o mundo \"" + worldName + "\".");
                return;
            }

            WorldUtil.setup(bukkitWorld);

            afterGenerate.run(bukkitWorld);

            plugin.getLogger().info("[SlimeWorld] Mundo vazio \"" + worldName + "\" criado com sucesso.");
        } catch (WorldAlreadyExistsException e) {
            plugin.getLogger().warning("O mundo \"" + worldName + "\" já existe.");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Erro ao criar o mundo \"" + worldName + "\".", e);
        }
    }

    @SneakyThrows
    public static void removeWorldsFromLoader(String loaderName) {
        SlimeLoader loader = SWMPlugin.getInstance().getLoader(loaderName);

        if (loader == null) {
            Engine.getLogger().info("Loader não encontrado!");
            return;
        }

        try {
            loader.listWorlds().forEach(world -> {
                try {
                    loader.deleteWorld(world);
                } catch (Exception e) {
                    Engine.getLogger().log(Level.WARNING, "Não foi possível deletar o mundo \"" + world + "\".", e);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static SlimeWorld loadWorld(SlimeLoader loader, String worldName, boolean readOnly, SlimePropertyMap propertyMap) throws UnknownWorldException, IOException, CorruptedWorldException, NewerFormatException, WorldInUseException {
        Objects.requireNonNull(loader, "Loader cannot be null");
        Objects.requireNonNull(worldName, "World name cannot be null");
        Objects.requireNonNull(propertyMap, "Properties cannot be null");

        long start = System.currentTimeMillis();

        Logging.info("Loading world " + worldName + ".");
        byte[] serializedWorld = loader.loadWorld(worldName, readOnly);
        CraftSlimeWorld world;

        try {
            world = LoaderUtils.deserializeWorld(loader, worldName, serializedWorld, propertyMap, readOnly);
        } catch (Exception ex) {
            if (!readOnly) {
                loader.unlockWorld(worldName);
            }

            throw ex;
        }

        Logging.info("World " + worldName + " deserialized and loaded in " + (System.currentTimeMillis() - start) + "ms.");

        return world;
    }


    @SneakyThrows
    public static void removeWorldsFromFileLoader() {
        removeWorldsFromFileLoader(true);
    }

    public static void removeWorldsFromFileLoader(boolean filterByNumber) {
        SlimeLoader loader = SWMPlugin.getInstance().getLoader(Constant.SLIME_FILE_LOADER);

        if (loader == null) {
            Engine.getLogger().info("Loader não encontrado!");
            return;
        }

        try {
            for (String worldName : loader.listWorlds()) {
                if (filterByNumber && !Validator.hasNumberInString(worldName)) continue;

                World world = Bukkit.getWorld(worldName);

                if (world != null) {
                    Bukkit.unloadWorld(world, false);
                    FileUtil.delete(world.getWorldFolder());
                }

                loader.deleteWorld(worldName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void unloadWorld(World world) {
        unloadWorld(world, () -> {
        });
    }

    public static void unloadWorld(World world, SlimeAction afterUnloadWorld) {
        SlimeLoader loader = SWMPlugin.getInstance().getLoader(Constant.SLIME_FILE_LOADER);

        if (loader == null) {
            Engine.getLogger().log(Level.WARNING, "Não foi possível encontrar o loader \"Hikari\".");
            return;
        }

        if (world == null) return;

        String worldName = world.getName();
        File file = world.getWorldFolder();

        try {
            Bukkit.unloadWorld(worldName, false);
            FileUtil.delete(file);

            loader.deleteWorld(worldName);

        } catch (Exception e) {
            Engine.getLogger().log(Level.WARNING, "Ocorreu um erro ao encerrar o mundo \"" + (worldName) + "\"...", e);
        }

        if (Bukkit.getWorld(worldName) == null) {
            Engine.getLogger().info("[SlimeWorld] Mundo \"" + worldName + "\" deletado! Executando ação...");

            afterUnloadWorld.run();
        } else {
            Engine.getLogger().info("[SlimeWorld] Não foi possível deletar o mundo \"" + worldName + "\".");
        }
    }

    public interface SlimeAction {
        void run();
    }
}
