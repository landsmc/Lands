package br.lands.dev.engine.util.list.serialization;

import lombok.SneakyThrows;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Serialization {

    @SneakyThrows
    public static String playerInventoryToBase64(PlayerInventory playerInventory) {
        return itemStackArrayToBase64(playerInventory.getContents());
    }

    @SneakyThrows
    public static String itemStackArrayToBase64(List<ItemStack> items) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {

            dataOutput.writeInt(items.size());

            for (ItemStack item : items) {
                dataOutput.writeObject(item); // grava diretamente o ItemStack
            }

            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to save item stacks.", e);
        }
    }

    @SneakyThrows
    public static String itemStackArrayToBase64(ItemStack... items) {
        return itemStackArrayToBase64(Arrays.asList(items));
    }

    @SneakyThrows
    public static List<ItemStack> itemStackArrayFromBase64(String base64) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(base64));
             BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {

            int size = dataInput.readInt();
            ItemStack[] items = new ItemStack[size];

            for (int i = 0; i < size; i++) {
                items[i] = (ItemStack) dataInput.readObject();
            }

            return Arrays.asList(items);
        } catch (ClassNotFoundException e) {
            throw new IOException("Unable to decode class list.", e);
        }
    }

    @SneakyThrows
    public static String itemStackToBase64(ItemStack item) {
        if (item == null) return "";

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {

            dataOutput.writeObject(item); // grava diretamente o ItemStack
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível salvar o item.", e);
        }
    }

    @SneakyThrows
    public static ItemStack itemStackFromBase64(String base64) {
        if (base64 == null || base64.isEmpty()) return null;

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(base64));
             BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {

            return (ItemStack) dataInput.readObject(); // lê diretamente o ItemStack
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Não foi possível carregar o item.", e);
        }
    }

    public static List<ItemStack> itemStackFromData(String data) {
        List<ItemStack> items = new ArrayList<>();
        String[] base64 = data.split(" @ ");

        String hotBarData = base64[0], internalData = base64[1];

        List<ItemStack> hotbar = itemStackArrayFromBase64(hotBarData);
        List<ItemStack> internal = itemStackArrayFromBase64(internalData);

        items.addAll(hotbar);
        items.addAll(internal);

        return items;
    }

    public static void sendInventoryToPlayerFromBase64WithColor(Player player, String base64, Material material, int colorId) {
        PlayerInventory inv = player.getInventory();
        inv.clear();

        String[] data = base64.split(" @ ");
        if (data.length < 2) {
            player.sendMessage("§cNão foi possível renderizar o seu inventário!");
            return;
        }

        String internal = data[0], hotBar = data[1];
        List<ItemStack> internalContents = itemStackArrayFromBase64(internal);
        List<ItemStack> hotBarContents = itemStackArrayFromBase64(hotBar);

        int slot = 9;
        for (ItemStack content : internalContents) {
            if (content == null) continue;
            if (slot > 35) break;

            if (content.getType().equals(material))
                content.setDurability((short) colorId);

            inv.setItem(slot++, content);
        }

        slot = 0;
        for (ItemStack content : hotBarContents) {
            if (content == null) continue;
            if (slot > 8) break;

            if (content.getType().equals(material))
                content.setDurability((short) colorId);

            inv.setItem(slot++, content);
        }
    }

    public static String serializeInventoryOfPlayer(Player player) {
        List<ItemStack> items = Arrays.asList(player.getInventory().getContents());

        List<ItemStack> hotBar = items.subList(0, 9);
        String hotbarSerialized = Serialization.itemStackArrayToBase64(hotBar);

        List<ItemStack> internalItems = items.subList(9, 36);
        String internalSerialized = Serialization.itemStackArrayToBase64(internalItems);

        String result = "%s @ %s".formatted(internalSerialized, hotbarSerialized);

        if (!BukkitUtil.isNotUsingArmors(player)) {
            ItemStack[] armor = player.getInventory().getArmorContents();
            String armorSerialized = Serialization.itemStackArrayToBase64(Arrays.asList(armor));
            result = result + " @ " + armorSerialized;
        }

        return result;
    }

    public static void sendInventoryToPlayerFromBase64(Player player, String base64) {
        PlayerInventory inv = player.getInventory();
        inv.clear();

        String[] data = base64.split(" @ ");
        if (data.length < 2) {
            player.sendMessage("§cNão foi possível renderizar o seu inventário!");
            return;
        }

        String internal = data[0], hotBar = data[1];
        List<ItemStack> internalContents = itemStackArrayFromBase64(internal);
        List<ItemStack> hotBarContents = itemStackArrayFromBase64(hotBar);

        int slot = 9;
        for (ItemStack content : internalContents) {
            if (slot > 35) break;
            inv.setItem(slot++, content);
        }

        slot = 0;
        for (ItemStack content : hotBarContents) {
            if (slot > 8) break;
            inv.setItem(slot++, content);
        }

        if (data.length > 2) {
            String armorData = data[2];
            List<ItemStack> armorContents = itemStackArrayFromBase64(armorData);
            inv.setArmorContents(armorContents.toArray(new ItemStack[0]));
        }
    }

    public static boolean isValidInventory(String base64) {
        if (base64 == null || !base64.contains(" @ ")) return false;
        String[] parts = base64.split(" @ ");
        if (parts.length < 2) return false;

        try {
            List<ItemStack> internalContents = itemStackArrayFromBase64(parts[0]);
            List<ItemStack> hotBarContents = itemStackArrayFromBase64(parts[1]);
            return !internalContents.isEmpty() || !hotBarContents.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}
