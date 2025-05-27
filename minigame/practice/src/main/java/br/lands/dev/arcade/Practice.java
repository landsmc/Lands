package br.lands.dev.arcade;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.util.option.ServerOptions;
import br.lands.dev.engine.bukkit.command.structure.BukkitCommandHandler;
import br.lands.dev.engine.bukkit.listener.ListenerHandler;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ShapelessRecipe;

public class Practice extends BukkitEngine {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando...");

        saveDefaultConfig();

        // Configurações do Servidor
        ServerOptions.CHANGE_SKIN_AND_TAG_IN_FAKE = false;
        ServerOptions.DAMAGE_ENABLED = true;

        ServerOptions.DROP_ITEM_ENABLED = true;
        ServerOptions.DEFAULT_CHAT = false;

        ServerOptions.BLOCK_PLACE = true;
        ServerOptions.BLOCK_BREAK = true;

        ServerOptions.BLOCK_INTERACTION_ENABLED = true;

        ServerOptions.BUCKET_ENABLED = true;
        ServerOptions.BLOCK_PHYSICS = true;

        Engine.setServerType(ServerType.PRACTICE);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade");

        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.game.list");

        handleRecipes();

        getLogger().info("Practice iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        getManager().getArcade().unload();

        super.onDisable();

        getLogger().info("Practice desligado com sucesso.");
    }

    protected void handleRecipes() {
        ShapelessRecipe recipe = new ShapelessRecipe(Item.of(Material.MUSHROOM_SOUP))
                .addIngredient(Material.BOWL);

        Bukkit.addRecipe(recipe.addIngredient(Material.INK_SACK, 3));
        Bukkit.addRecipe(recipe.addIngredient(Material.CACTUS));
    }
}
