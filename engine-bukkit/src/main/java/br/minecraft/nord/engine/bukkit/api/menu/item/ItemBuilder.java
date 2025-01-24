package br.minecraft.nord.engine.bukkit.api.menu.item;

import br.minecraft.nord.engine.bukkit.api.menu.item.objects.ItemClick;
import br.minecraft.nord.engine.bukkit.api.menu.item.objects.ItemInteract;
import br.minecraft.nord.engine.bukkit.api.menu.item.objects.ItemUpdater;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import br.minecraft.nord.engine.util.Util;
import br.minecraft.nord.engine.util.list.StringUtil;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.*;

import java.lang.reflect.Field;
import java.util.*;

@Getter
public class ItemBuilder extends ItemStack {

    @Getter
    protected static final Set<ItemBuilder> itemList = new HashSet<>();

    protected ItemMeta meta = getItemMeta();

    private ItemClick click;
    private ItemInteract interact;

    private ItemUpdater updater;

    public ItemBuilder(Material type) {
        super(type);
    }

    public ItemBuilder(String type) {
        super(Material.getMaterial(type));
    }

    public ItemBuilder(Material type, int amount) {
        super(type, amount);
    }

    public ItemBuilder(Material type, int amount, int id) {
        super(type, amount, (short) id);
    }

    public static ItemBuilder of(Material type) {
        return new ItemBuilder(type);
    }

    public static ItemBuilder of(Material type, String name) {
        return new ItemBuilder(type).name(name);
    }

    public static ItemBuilder of(Material type, int id) {
        return new ItemBuilder(type, 1, id);
    }

    public static ItemBuilder of(Material type, int id, String name, String... lore) {
        return new ItemBuilder(type, 1, id).name(name).lore(lore);
    }

    public static ItemBuilder of(Material type, int id, String name, List<String> lore) {
        return new ItemBuilder(type, 1, id).name(name).lore(lore);
    }

    public static ItemBuilder of(Material type, int id, String name) {
        return new ItemBuilder(type, 1, id).name(name);
    }

    public static ItemBuilder of(Material type, String name, String... lore) {
        return new ItemBuilder(type).name(name).lore(lore);
    }

    public static ItemBuilder of(Material type, String name, List<String> lore) {
        return new ItemBuilder(type).name(name).lore(lore);
    }

    public ItemBuilder clone() {
        ItemBuilder clone = new ItemBuilder(getType(), getAmount(), getDurability());

        if (this.hasItemMeta()) {
            ItemMeta meta = this.getItemMeta().clone();

            clone.updateMeta(meta);
        }

        return clone;
    }

    /* Object Methods */
    public String getName() {
        return getType().name();
    }

    public void updateMeta(ItemMeta meta) {
        this.meta = meta;
        setItemMeta(meta);
    }

    public static ItemBuilder convertItem(ItemStack stack) {
        return itemList.stream().filter(item -> item.isSimilar(stack)).findFirst().orElse(null);
    }

    public static ItemBuilder fromStack(ItemStack stack) {
        ItemBuilder item = new ItemBuilder(stack.getType());

        item.setAmount(stack.getAmount());
        item.setDurability(stack.getDurability());
        item.setData(stack.getData());

        ItemMeta meta = stack.getItemMeta();

        if (meta != null) {
            if (meta instanceof BannerMeta) {
                BannerMeta bm = (BannerMeta) meta;

                item.setItemMeta(bm);
            } else if (meta instanceof SkullMeta) {
                SkullMeta sm = (SkullMeta) meta;

                item.setItemMeta(sm);
            } else {
                item.setItemMeta(meta);

                if (meta.hasEnchants()) {
                    for (Enchantment enchantment : meta.getEnchants().keySet()) {
                        try {
                            item.enchantment(enchantment, meta.getEnchantLevel(enchantment));
                        } catch (IllegalArgumentException ignored) {
                            item.addUnsafeEnchantment(enchantment, meta.getEnchantLevel(enchantment));
                        }
                    }
                }
            }
        }

        return item;
    }

    public static boolean exists(ItemStack stack) {
        return itemList.stream().anyMatch(item -> item.isSimilar(stack));
    }

    public String typeName() {
        return getType().name();
    }

    public ItemBuilder click(ItemClick click) {
        this.click = click;

        itemList.add(this);
        return this;
    }

    public ItemBuilder interact(ItemInteract interact) {
        this.interact = interact;

        itemList.add(this);
        return this;
    }

    public ItemBuilder updater(ItemUpdater updater) {
        this.updater = updater;

        itemList.add(this);
        return this;
    }

    /* Item Stack Methods */
    public ItemBuilder type(Material type) {
        setType(type);
        return this;
    }

    public ItemBuilder name(String name) {
        meta.setDisplayName(Util.color(name));

        updateMeta(meta);
        return this;
    }

    public ItemBuilder unbreakable() {
        meta.spigot().setUnbreakable(true);
        updateMeta(meta);
        return this;
    }

    public ItemBuilder leatherColor(Color color) {
        LeatherArmorMeta armorMeta = (LeatherArmorMeta) meta;

        armorMeta.setLore(null);
        armorMeta.setColor(color);

        updateMeta(armorMeta);
        return this;
    }

    public ItemBuilder amount(int amount) {
        setAmount(amount);
        return this;
    }

    public ItemBuilder durability(int durability) {
        setDurability((short) durability);
        return this;
    }

    public ItemBuilder lore(List<String> lore) {
        List<String> translatedLore = new ArrayList<>();

        lore.forEach(line -> translatedLore.add(ChatColor.translateAlternateColorCodes('&', line)));

        meta.setLore(translatedLore);

        updateMeta(meta);
        return this;
    }

    public ItemBuilder lore(String... lore) {
        meta.setLore(Arrays.asList(lore));

        updateMeta(meta);
        return this;
    }

    public ItemBuilder lore(String lore) {
        meta.setLore(StringUtil.formatForLore(lore));

        updateMeta(meta);
        return this;
    }

    public ItemBuilder flags(ItemFlag... flags) {
        meta.addItemFlags(flags);

        updateMeta(meta);
        return this;
    }

    public ItemBuilder enchantment(Enchantment enchantment, int level) {
        meta.addEnchant(enchantment, level, true);

        updateMeta(meta);
        return this;
    }

    public ItemBuilder unsafeEnchantment(Enchantment enchantment, int level) {
        addUnsafeEnchantment(enchantment, level);

        updateMeta(meta);
        return this;
    }

    public ItemBuilder enchantmentBook(Enchantment enchantment, int level) {
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) this.meta;

        meta.addStoredEnchant(enchantment, level, true);
        updateMeta(meta);

        return this;
    }

    public boolean hasEnchantments() {
        return meta.hasEnchants();
    }

    public ItemBuilder skullByName(String name) {
        SkullMeta skullMeta = (SkullMeta) meta;

        skullMeta.setOwner(name);
        updateMeta(skullMeta);

        return this;
    }

    public ItemBuilder skullByUrl(String url) {
        SkullMeta skullMeta = (SkullMeta) meta;

        if (url != null) {
            GameProfile profile = new GameProfile(UUID.randomUUID(), null);

            profile.getProperties().put("textures", new Property("textures", Base64.getEncoder()
                    .encodeToString(("{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + url + "\"}}}").getBytes())));

            try {
                Field field = skullMeta.getClass().getDeclaredField("profile");
                field.setAccessible(true);
                field.set(skullMeta, profile);

                updateMeta(skullMeta);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return this;
    }

    public ItemBuilder skullByBase64(String value) {
        SkullMeta itemMeta = (SkullMeta) meta;

        GameProfile profile = new GameProfile(UUID.randomUUID(), null);
        profile.getProperties().put("textures", new Property("textures", value));

        Field field;
        try {
            field = itemMeta.getClass().getDeclaredField("profile");
            field.setAccessible(true);
            field.set(itemMeta, profile);
        } catch (NoSuchFieldException | IllegalArgumentException | IllegalAccessException e) {
            e.printStackTrace();
        }

        updateMeta(itemMeta);
        return this;
    }
}