package net.server.lands.arcade;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.util.option.ServerOptions;
import net.server.lands.engine.bukkit.command.structure.BukkitCommandHandler;
import net.server.lands.engine.bukkit.listener.ListenerHandler;
import net.server.lands.engine.server.enums.ServerType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.Set;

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

        Engine.getLocalServer().setWhitelist(true, Set.of(), Set.of());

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
