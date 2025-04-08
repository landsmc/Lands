package net.server.lands.engine.api.item;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.objects.ItemClick;
import net.server.lands.engine.api.item.objects.ItemInteract;
import net.server.lands.engine.api.item.objects.ItemTag;
import net.server.lands.engine.api.item.objects.ItemUpdater;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.api.item.placeholder.ItemPlaceholder;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.StringUtil;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Field;
import java.util.*;
import java.util.logging.Level;

@Getter
public class Item extends ItemStack {

    @Getter
    protected static final Set<Item> itemList = new HashSet<>();

    protected ItemMeta meta = getItemMeta();

    private ItemClick click;
    private ItemInteract interact;

    private ItemUpdater updater;

    private final Set<ItemTag> tags = new HashSet<>();

    public Item(Material type) {
        super(type);
    }

    public Item(String type) {
        super(Material.getMaterial(type));
    }

    public Item(Material type, int amount) {
        super(type, amount);
    }

    public Item(Material type, int amount, int id) {
        super(type, amount, (short) id);
    }

    public static Item of(Material type) {
        return new Item(type);
    }

    public static Item of(Material type, String name) {
        return new Item(type).name(name);
    }

    public static Item of(Material type, int id) {
        return new Item(type, 1, id);
    }

    public static Item of(Material type, int id, String name, String... lore) {
        return new Item(type, 1, id).name(name).lore(lore);
    }

    public static Item of(Material type, int id, String name, List<String> lore) {
        return new Item(type, 1, id).name(name).lore(lore);
    }

    public static Item of(Material type, int id, int amount) {
        return new Item(type, amount, id);
    }

    public static Item of(Material type, int id, String name) {
        return new Item(type, 1, id).name(name);
    }

    public static Item of(Material type, String name, String... lore) {
        return new Item(type).name(name).lore(lore);
    }

    public static Item of(Material type, String name, List<String> lore) {
        return new Item(type).name(name).lore(lore);
    }

    public static Item deserialize(String data, ItemPlaceholder... placeholders) {
        if (data == null || data.isEmpty()) return null;

        try {
            data = ChatColor.translateAlternateColorCodes('&', data.replace("\\n", "\n"));

            // Implementando placeholders
            for (ItemPlaceholder placeholder : placeholders)
                data = data.replace(placeholder.getKey(), placeholder.getValue() != null ? placeholder.getValue().toString() : placeholder.getKey());

            String[] split = data.split(" : ");

            String[] materialSplit = split[0].split(":");
            String materialName = materialSplit[0];

            Item item = Item.of(Material.matchMaterial(materialName));
            if (materialSplit.length > 1)
                item.durability((short) Integer.parseInt(materialSplit[1]));

            if (split.length > 1)
                item.amount(Integer.parseInt(split[1]));

            // Obtendo MetaData do item uma única vez
            ItemMeta meta = item.getItemMeta();
            SkullMeta skullMeta = meta instanceof SkullMeta ? (SkullMeta) meta : null;
            EnchantmentStorageMeta enchantmentMeta = meta instanceof EnchantmentStorageMeta ? (EnchantmentStorageMeta) meta : null;
            BookMeta bookMeta = meta instanceof BookMeta ? (BookMeta) meta : null;
            PotionMeta potionMeta = meta instanceof PotionMeta ? (PotionMeta) meta : null;

            List<String> lore = new ArrayList<>();

            for (int index = 2; index < split.length; index++) {
                String option = split[index];
                int separatorIndex = option.indexOf("=");
                if (separatorIndex == -1) continue;

                String key = option.substring(0, separatorIndex);
                String value = option.substring(separatorIndex + 1);

                switch (key) {
                    case "display":
                        item.name(ChatColor.translateAlternateColorCodes('&', value));
                        break;

                    case "lore":
                        for (String line : value.split("\n")) {
                            if (!line.contains("&j")) lore.add(ChatColor.translateAlternateColorCodes('&', line));
                        }
                        break;

                    case "enchantments":
                        for (String ench : value.split("\n")) {
                            String[] parts = ench.split(":");
                            Enchantment enchantment = Enchantment.getByName(parts[0]);
                            int level = Integer.parseInt(parts[1]);

                            if (enchantment != null) {
                                if (enchantmentMeta != null) {
                                    enchantmentMeta.addStoredEnchant(enchantment, level, true);
                                } else {
                                    item.enchantment(enchantment, level);
                                }
                            }
                        }
                        break;

                    case "owner":
                        if (skullMeta != null) skullMeta.setOwner(value);
                        break;

                    case "skinvalue":
                        if (skullMeta != null) item.skullByBase64(value);
                        break;

                    case "page":
                        if (bookMeta != null) bookMeta.setPages(value.split("\\{page}"));
                        break;

                    case "author":
                        if (bookMeta != null) bookMeta.setAuthor(value);
                        break;

                    case "title":
                        if (bookMeta != null) bookMeta.setTitle(value);
                        break;

                    case "effect":
                        if (potionMeta != null) {
                            String[] effectParts = value.split("\n");
                            PotionEffectType effectType = PotionEffectType.getByName(effectParts[0]);
                            int duration = Integer.parseInt(effectParts[2]);
                            int amplifier = Integer.parseInt(effectParts[1]);

                            if (effectType != null) {
                                potionMeta.addCustomEffect(new PotionEffect(effectType, duration, amplifier), false);
                            }
                        }
                        break;

                    case "flags":
                        if (value.equalsIgnoreCase("all")) {
                            item.flags(ItemFlag.values());
                        } else {
                            for (String flag : value.split("\n")) {
                                try {
                                    item.flags(ItemFlag.valueOf(flag.toUpperCase()));
                                } catch (IllegalArgumentException ignored) {
                                }
                            }
                        }
                        break;
                }
            }

            if (!lore.isEmpty()) item.lore(lore);
            return item;

        } catch (NumberFormatException e) {
            Engine.getLogger().log(Level.SEVERE, "Erro ao converter número ao descompactar item \"" + data + "\"", e);
        } catch (Exception e) {
            Engine.getLogger().log(Level.SEVERE, "Erro inesperado ao descompactar item \"" + data + "\"", e);
        }

        return null;
    }

    public Item clone() {
        Item clone = new Item(getType(), getAmount(), getDurability());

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

    public static Item convertItem(ItemStack stack) {
        return itemList.stream().filter(item -> item.isSimilar(stack)).findFirst().orElse(null);
    }

    public static Item fromStack(ItemStack stack) {
        Item item = new Item(stack.getType());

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
        if (stack == null || stack.isType(Material.AIR)) return false;

        return itemList.stream().anyMatch(item -> item.isSimilar(stack));
    }

    public String typeName() {
        return getType().name();
    }

    public Item click(ItemClick click) {
        this.click = click;

        itemList.add(this);
        return this;
    }

    public Item interact(ItemInteract interact) {
        this.interact = interact;

        itemList.add(this);
        return this;
    }

    public Item updater(ItemUpdater updater) {
        this.updater = updater;

        itemList.add(this);
        return this;
    }

    public Item tags(ItemTag... tags) {
        this.tags.addAll(Arrays.asList(tags));

        itemList.add(this);
        return this;
    }

    public boolean hasTag(String key) {
        return tags.stream().anyMatch(tag -> tag.getKey().equalsIgnoreCase(key));
    }

    public Object getTag(String key) {
        ItemTag tag = tags.stream().filter(search -> search.getKey().equalsIgnoreCase(key)).findFirst().orElse(null);

        return tag != null ? tag.getValue() : null;
    }

    /* Item Stack Methods */
    public Item type(Material type) {
        setType(type);
        return this;
    }

    public Item name(String name) {
        meta.setDisplayName(Util.color(name));

        updateMeta(meta);
        return this;
    }

    public Item unbreakable() {
        meta.spigot().setUnbreakable(true);
        updateMeta(meta);
        return this;
    }

    public Item leatherColor(Color color) {
        LeatherArmorMeta armorMeta = (LeatherArmorMeta) meta;

        armorMeta.setLore(null);
        armorMeta.setColor(color);

        updateMeta(armorMeta);
        return this;
    }

    public Item amount(int amount) {
        setAmount(amount);
        return this;
    }

    public Item durability(int durability) {
        setDurability((short) durability);
        return this;
    }

    public Item lore(List<String> lore) {
        List<String> translatedLore = new ArrayList<>();

        lore.forEach(line -> translatedLore.add(ChatColor.translateAlternateColorCodes('&', line)));

        meta.setLore(translatedLore);

        updateMeta(meta);
        return this;
    }

    public Item lore(String... lore) {
        meta.setLore(Arrays.asList(lore));

        updateMeta(meta);
        return this;
    }

    public Item lore(String lore) {
        meta.setLore(StringUtil.formatForLore(lore));

        updateMeta(meta);
        return this;
    }

    public Item flags(ItemFlag... flags) {
        meta.addItemFlags(flags);

        updateMeta(meta);
        return this;
    }

    public Item enchantment(Enchantment enchantment, int level) {
        meta.addEnchant(enchantment, level, true);

        updateMeta(meta);
        return this;
    }

    public Item unsafeEnchantment(Enchantment enchantment, int level) {
        addUnsafeEnchantment(enchantment, level);

        updateMeta(meta);
        return this;
    }

    public Item enchantmentBook(Enchantment enchantment, int level) {
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) this.meta;

        meta.addStoredEnchant(enchantment, level, true);
        updateMeta(meta);

        return this;
    }

    public boolean hasEnchantments() {
        return meta.hasEnchants();
    }

    public Item skullByName(String name) {
        SkullMeta skullMeta = (SkullMeta) meta;

        skullMeta.setOwner(name);
        updateMeta(skullMeta);

        return this;
    }

    public Item skullByUrl(String url) {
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

    public Item skullByBase64(String value) {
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