package br.lands.dev.engine.bukkit.util.translator;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;

public class ItemTranslator {

    private static final Map<Material, String> TRANSLATIONS = new HashMap<>();

    static {
        TRANSLATIONS.put(Material.DIAMOND_SWORD, "Espada de Diamante");
        TRANSLATIONS.put(Material.IRON_SWORD, "Espada de Ferro");
        TRANSLATIONS.put(Material.STONE_SWORD, "Espada de Pedra");
        TRANSLATIONS.put(Material.WOOD_SWORD, "Espada de Madeira");
        TRANSLATIONS.put(Material.GOLD_SWORD, "Espada de Ouro");

        TRANSLATIONS.put(Material.DIAMOND_PICKAXE, "Picareta de Diamante");
        TRANSLATIONS.put(Material.IRON_PICKAXE, "Picareta de Ferro");
        TRANSLATIONS.put(Material.STONE_PICKAXE, "Picareta de Pedra");
        TRANSLATIONS.put(Material.WOOD_PICKAXE, "Picareta de Madeira");
        TRANSLATIONS.put(Material.GOLD_PICKAXE, "Picareta de Ouro");

        TRANSLATIONS.put(Material.APPLE, "Maçã");
        TRANSLATIONS.put(Material.GOLDEN_APPLE, "Maçã Dourada");

        TRANSLATIONS.put(Material.DIAMOND, "Diamante");
        TRANSLATIONS.put(Material.IRON_INGOT, "Barra de Ferro");
        TRANSLATIONS.put(Material.GOLD_INGOT, "Barra de Ouro");
        TRANSLATIONS.put(Material.EMERALD, "Esmeralda");

        TRANSLATIONS.put(Material.BOW, "Arco");
        TRANSLATIONS.put(Material.ARROW, "Flecha");

        TRANSLATIONS.put(Material.BREAD, "Pão");
        TRANSLATIONS.put(Material.COOKED_BEEF, "Bife");
        TRANSLATIONS.put(Material.COOKED_CHICKEN, "Frango Assado");
        TRANSLATIONS.put(Material.GRILLED_PORK, "Carne de Porco Assada");
        TRANSLATIONS.put(Material.MELON, "Melancia");

        TRANSLATIONS.put(Material.COBBLESTONE, "Pedregulho");
        TRANSLATIONS.put(Material.STONE, "Pedra");
        TRANSLATIONS.put(Material.DIRT, "Terra");
        TRANSLATIONS.put(Material.GRASS, "Grama");

        TRANSLATIONS.put(Material.WOOD, "Madeira");
        TRANSLATIONS.put(Material.LOG, "Tronco");

        TRANSLATIONS.put(Material.TORCH, "Tocha");
        TRANSLATIONS.put(Material.STICK, "Graveto");

        TRANSLATIONS.put(Material.CHEST, "Baú");
        TRANSLATIONS.put(Material.ENDER_CHEST, "Baú do Fim");
        TRANSLATIONS.put(Material.WORKBENCH, "Mesa de Trabalho");
        TRANSLATIONS.put(Material.FURNACE, "Fornalha");

        TRANSLATIONS.put(Material.LADDER, "Escada");
        TRANSLATIONS.put(Material.BED, "Cama");
        TRANSLATIONS.put(Material.ANVIL, "Bigorna");

        TRANSLATIONS.put(Material.SIGN, "Placa");
        TRANSLATIONS.put(Material.BOOK, "Livro");
        TRANSLATIONS.put(Material.BOOK_AND_QUILL, "Livro com Pena");

        TRANSLATIONS.put(Material.LEATHER_HELMET, "Capacete de Couro");
        TRANSLATIONS.put(Material.IRON_CHESTPLATE, "Peitoral de Ferro");
        TRANSLATIONS.put(Material.DIAMOND_BOOTS, "Botas de Diamante");
    }

    public static String translate(Material material) {
        return TRANSLATIONS.getOrDefault(material, formatMaterialName(material));
    }

    private static String formatMaterialName(Material material) {
        String name = material.name().toLowerCase().replace("_", " ");
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
