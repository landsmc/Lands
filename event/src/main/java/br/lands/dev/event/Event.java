package br.lands.dev.event;

import br.lands.dev.engine.api.arcade.slime.SlimeWorldApi;
import br.lands.dev.engine.api.item.Item;
import lombok.Getter;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandHandler;
import br.lands.dev.engine.bukkit.listener.ListenerHandler;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.server.Server;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.event.controller.SkitController;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.game.variable.Variable;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.Objects;

public class Event extends BukkitEngine {

    @Getter
    private static Game game;

    @Override
    public void onLoad() {
        super.onLoad();

        Engine.setServerType(ServerType.EVENT);

        ServerOptions.DAMAGE_ENABLED = true;
        ServerOptions.FOOD_ENABLED = Boolean.TRUE.equals(Variable.FOOD.getValueAs(Boolean.class));

        ServerOptions.DROP_ITEM_ENABLED = Boolean.TRUE.equals(Variable.DROPS.getValueAs(Boolean.class));
        ServerOptions.CHAT_ENABLED = true;

        ServerOptions.BLOCK_PLACE = Boolean.TRUE.equals(Variable.BUILD.getValueAs(Boolean.class));
        ServerOptions.BLOCK_BREAK = Boolean.TRUE.equals(Variable.BUILD.getValueAs(Boolean.class));

        ServerOptions.BUCKET_ENABLED = Boolean.TRUE.equals(Variable.BUCKET.getValueAs(Boolean.class));

        ServerOptions.LAVA_DAMAGE = Objects.requireNonNull(Variable.LAVA_DAMAGE.getValueAs(Double.class));

        ServerOptions.BLOCK_PHYSICS = Boolean.TRUE.equals(Variable.PHYSICS.getValueAs(Boolean.class));
        ServerOptions.BLOCK_INTERACTION_ENABLED = true;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        Server local = Engine.getLocalServer();

        local.writeProperty("enabled", false);

        SlimeWorldApi.removeWorldsFromFileLoader(false);

        game = new Game();

        this.handleRecipes();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".event.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".event.listener");

        getLogger().info("Plugin iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        SkitController.clear();

        super.onDisable();
    }

    protected void handleRecipes() {
        ShapelessRecipe cocoaSoup = new ShapelessRecipe(Item.of(Material.MUSHROOM_SOUP))
                .addIngredient(Material.BOWL)
                .addIngredient(Material.INK_SACK, 3);
        Bukkit.addRecipe(cocoaSoup);

        ShapelessRecipe cactusSoup = new ShapelessRecipe(Item.of(Material.MUSHROOM_SOUP))
                .addIngredient(Material.BOWL)
                .addIngredient(Material.CACTUS);

        Bukkit.addRecipe(cactusSoup);

        ShapelessRecipe flowerSoup = new ShapelessRecipe(Item.of(Material.MUSHROOM_SOUP))
                .addIngredient(Material.BOWL)
                .addIngredient(Material.RED_ROSE)
                .addIngredient(Material.YELLOW_FLOWER);

        Bukkit.addRecipe(flowerSoup);
    }
}
