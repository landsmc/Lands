package br.lands.dev.engine.member.type.bedwars.objects.enums.item;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedOre;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedShop;
import br.lands.dev.engine.member.type.bedwars.objects.enums.item.flag.BedItemFlag;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;

@Getter
@AllArgsConstructor
public enum BedWarsItem {

    /* Blocks Item List */
    BLOCKS_WOOL("Lã", BedShop.BLOCKS, BedOre.IRON, new Item(Material.WOOL, 16), 4,
            asList("§7Um bloco útil para fazer pontes",
                    "§7entre as ilhas. Ficará da",
                    "§7cor do seu time.")),
    BLOCKS_WOOD("Madeira", BedShop.BLOCKS, BedOre.GOLD, new Item(Material.WOOD, 16), 4, asList(
            "§7Útil para defender sua cama,",
            "§7resistente contra picaretas."
    )),
    BLOCK_CLAY("Argila", BedShop.BLOCKS, BedOre.IRON, new Item(Material.STAINED_CLAY, 16), 12, asList(
            "§7Bloco sólido o suficiente",
            "§7para proteger sua cama."
    )),
    BLOCKS_GLASS("Vidro à prova de explosões", BedShop.BLOCKS, BedOre.IRON, new Item(Material.STAINED_GLASS, 4), 12,
            singletonList(RoomType.CASUAL), asList(
            "§7Proteja-se contra qualquer",
            "§7explosão sofrida."
    )),
    BLOCKS_END("Blocos do Fim", BedShop.BLOCKS, BedOre.IRON, new Item(Material.ENDER_STONE, 12), 24, asList(
            "§7Um pouco mais duro que a Argila",
            "§7protege um pouco de explosões."
    )),
    BLOCKS_LADDER("Escadas", BedShop.BLOCKS, BedOre.IRON, new Item(Material.LADDER, 16), 4,
            singletonList("§7Evite levar danos desnecessários.")),
    BLOCKS_OBSIDIAN("Obsidiana", BedShop.BLOCKS, BedOre.EMERALD, new Item(Material.OBSIDIAN, 4), 4,
            singletonList(RoomType.CASUAL), singletonList("§7Obtenha uma proteção máxima na sua cama.")),

    /* Combat Item List */
    COMBAT_STONE_SWORD("Espada de Pedra", BedShop.COMBAT, BedOre.IRON, Item.of(Material.STONE_SWORD), 10),
    COMBAT_IRON_SWORD("Espada de Ferro", BedShop.COMBAT, BedOre.GOLD, Item.of(Material.IRON_SWORD), 7),
    COMBAT_DIAMOND_SWORD("Espada de Diamante", BedShop.COMBAT, BedOre.EMERALD, Item.of(Material.DIAMOND_SWORD), 4),
    COMBAT_STICK("Graveto", BedShop.COMBAT, BedOre.GOLD, Item.of(Material.STICK).enchantment(Enchantment.KNOCKBACK, 1), 5),

    /* Armor Item List */
    ARMOR_CHAINMAIL("Armadura de Malha", BedShop.ARMOR, BedOre.IRON, Item.of(Material.CHAINMAIL_BOOTS), 20,
            singletonList("§7Você não perde ao morrer.")),
    ARMOR_IRON("Armadura de Ferro", BedShop.ARMOR, BedOre.GOLD, Item.of(Material.IRON_BOOTS), 12,
            singletonList("§7Você não perde ao morrer.")),
    ARMOR_DIAMOND("Armadura de Diamante", BedShop.ARMOR, BedOre.EMERALD, Item.of(Material.DIAMOND_BOOTS), 6,
            singletonList("§7Você não perde ao morrer.")),

    /* Tools Item List */
    TOOLS_SHEARS("Tesoura", BedShop.TOOLS, BedOre.IRON, Item.of(Material.SHEARS),
            20, singletonList("§7Você não perde ao morrer.")),
    TOOLS_WOOD_PICKAXE("Picareta de Madeira (Eficiência I)", BedShop.TOOLS, BedOre.IRON, Item.of(Material.WOOD_PICKAXE).enchantment(Enchantment.DIG_SPEED, 1),
            10, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),
    TOOLS_IRON_PICKAXE("Picareta de Ferro (Eficiência II)", BedShop.TOOLS, BedOre.IRON, Item.of(Material.IRON_PICKAXE).enchantment(Enchantment.DIG_SPEED, 2),
            20, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),
    TOOLS_GOLD_PICKAXE("Picareta de Ouro (Eficiência III)", BedShop.TOOLS, BedOre.GOLD, Item.of(Material.GOLD_PICKAXE).enchantment(Enchantment.DIG_SPEED, 3),
            8, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),
    TOOLS_DIAMOND_PICKAXE("Picareta de Diamante (Eficiência IV)", BedShop.TOOLS, BedOre.GOLD, Item.of(Material.DIAMOND_PICKAXE).enchantment(Enchantment.DIG_SPEED, 3),
            16, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),
    TOOLS_WOOD_AXE("Machado de Madeira (Eficiência I)", BedShop.TOOLS, BedOre.IRON, Item.of(Material.WOOD_AXE).enchantment(Enchantment.DIG_SPEED, 1),
            10, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),
    TOOLS_IRON_AXE("Machado de Ferro (Eficiência II)", BedShop.TOOLS, BedOre.IRON, Item.of(Material.IRON_AXE).enchantment(Enchantment.DIG_SPEED, 2),
            20, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),
    TOOLS_GOLD_AXE("Machado de Ouro (Eficiência III)", BedShop.TOOLS, BedOre.GOLD, Item.of(Material.GOLD_AXE).enchantment(Enchantment.DIG_SPEED, 3),
            8, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),
    TOOLS_DIAMOND_AXE("Machado de Diamante (Eficiência IV)", BedShop.TOOLS, BedOre.GOLD, Item.of(Material.DIAMOND_AXE).enchantment(Enchantment.DIG_SPEED, 3),
            16, List.of("§7Você sempre renascerá com", "§7pelo menos o último nível.")),

    /* Artillery Item List */
    ARTILLERY_ARROW("Flechas", BedShop.ARTILLERY, BedOre.GOLD, new Item(Material.ARROW, 8), 2, singletonList(RoomType.CASUAL), new ArrayList<>()),
    ARTILLERY_BOW("Arco", BedShop.ARTILLERY, BedOre.GOLD, Item.of(Material.BOW), 12, singletonList(RoomType.CASUAL), new ArrayList<>()),
    ARTILLERY_BOW_STRENGTH("Arco (Força I)", BedShop.ARTILLERY, BedOre.GOLD, Item.of(Material.BOW)
            .enchantment(Enchantment.ARROW_DAMAGE, 1), 24, singletonList(RoomType.CASUAL), new ArrayList<>()), // adicionar força I
    ARTILLERY_BOW_STRENGTH_IMPACT("Arco (Força e Impacto I)", BedShop.ARTILLERY, BedOre.EMERALD, Item.of(Material.BOW)
            .enchantment(Enchantment.ARROW_DAMAGE, 1)
            .enchantment(Enchantment.ARROW_KNOCKBACK, 1), 6, singletonList(RoomType.CASUAL), new ArrayList<>()),

    /* Potions Item List */
    POTIONS_AGILITY("Poção Agilidade II", BedShop.POTION, BedOre.EMERALD, new Item(Material.POTION, 1, 2)
            .name("§ePoção Agilidade II (45 segundos)")
            .flags(ItemFlag.values())
            .lore(List.of()), 1, singletonList("§745 segundos ágil.")),
    POTIONS_SUPER_JUMP("Poção Super Pulo V", BedShop.POTION, BedOre.EMERALD, new Item(Material.POTION, 1, 11)
            .name("§aPoção Super Pulo V (45 segundos)")
            .flags(ItemFlag.values())
            .lore(List.of()), 2, singletonList("§745 segundos pulando alto.")),
    POTIONS_INVISIBILITY("Poção Invisibilidade", BedShop.POTION, BedOre.EMERALD, new Item(Material.POTION, 1, 14)
            .name("§bPoção Invisibilidade (30 segundos)")
            .flags(ItemFlag.values())
            .lore(List.of()), 2, singletonList("§730 segundos invisível.")),
    POTIONS_SLOWNESS("Poção Lentidão Arremessável", BedShop.POTION, BedOre.EMERALD, new Item(Material.POTION, 1, 16394)
            .name("§6Poção Lentidão II (5 segundos)")
            .flags(ItemFlag.values())
            .lore(List.of()), 1, singletonList("§75 segundos lento")),

    /* Util Item List */
    UTIL_GOLD_APPLE("Maçã Dourada", BedShop.UTIL, BedOre.GOLD, Item.of(Material.GOLDEN_APPLE), 3, new ArrayList<>()),
    UTIL_MOTH_BALL("Bolinha de traça", BedShop.UTIL, BedOre.IRON, Item.of(Material.SNOW_BALL, "§eBolinha de traça"), 40, asList(
            "§7Invoque 3 traças onde a Bola",
            "§7de Neve cair. Dura 15 segundos.")),
    UTIL_FIREBALL("Fireball", BedShop.UTIL, BedOre.IRON, Item.of(Material.FIREBALL, "§cBola de Fogo"), 40,
            singletonList(RoomType.CASUAL), new ArrayList<>()),
    UTIL_SLINGSHOT("Estilingue", BedShop.UTIL, BedOre.GOLD, Item.of(Material.MAGMA_CREAM, "§eEstilingue"), 7,
            singletonList(RoomType.CASUAL), new ArrayList<>()),
    UTIL_DEFENSE("Defesa dos Sonhos", BedShop.UTIL, BedOre.IRON, Item.of(Material.MONSTER_EGG, "§eDefesa dos Sonhos"), 90, asList(
            "§7Invoque um Golem de Ferro para",
            "§7proteger sua base. Dura 4 minutos.")),
    UTIL_TNT("TNT", BedShop.UTIL, BedOre.GOLD, Item.of(Material.TNT, "§cExplosivo"), 4,
            asList("§7Uma TNT instantânea, exploda",
                    "§7tudo pela frente.")),
    UTIL_PEARL("Ender Pearl", BedShop.UTIL, BedOre.EMERALD, Item.of(Material.ENDER_PEARL), 2, new ArrayList<>()),
    UTIL_WATER_BUCKET("Balde de Água", BedShop.UTIL, BedOre.GOLD, Item.of(Material.WATER_BUCKET), 3,
            singletonList("§7Proteja contra TNT's")),
    UTIL_MILK_BUCKET("Leitinho Mágico", BedShop.UTIL, BedOre.GOLD, Item.of(Material.MILK_BUCKET, "§dLeite Mágico"), 2,
            asList("§7Fique imune às armadilhas durante",
                    "§730 segundos.")),
    UTIL_JUMPER("Jumper", BedShop.UTIL, BedOre.EMERALD, Item.of(Material.SLIME_BLOCK, "§aJumper"), 2,
            singletonList(RoomType.CASUAL), asList(
            "§7Use os slimes para pular",
            "§7o mais alto possível.")),
    UTIL_SPONGE("Esponja", BedShop.UTIL, BedOre.GOLD, new Item(Material.SPONGE, 4), 1, asList(
            "§7Seque toda água onde o bloco",
            "§7for colocado.")),
    UTIL_EGG("Ovo de Pontes", BedShop.UTIL, BedOre.EMERALD, Item.of(Material.EGG, "§6Ovo de Pontes"), 1, asList(
            "§7Faça pontes automaticamente!",
            "§7irado né?")),
    UTIL_TRACKING("Rastreador", BedShop.UTIL, BedOre.EMERALD, Item.of(Material.COMPASS, "§cRastreador"), 2,
            asList(RoomType.CASUAL, RoomType.RANKED),
            asList("§7Localize os times inimigos.", "§7Uso único."),
            singletonList(BedItemFlag.CAN_BUY_AFTER_BED_BREAK)),
    UTIL_HOOK("Gancho", BedShop.UTIL, BedOre.GOLD, Item.of(Material.LEASH, "§eGancho"), 6,
            asList("§7Atire um projétil de pesca", "§7e puxe o inimigo para perto."));

    private final String name;

    private final BedShop shop;
    private final BedOre ore;

    private final ItemStack stack;

    private final int price;

    private final List<RoomType> types;
    private final List<String> lore;

    private final List<BedItemFlag> flags;

    private static final Map<String, BedWarsItem> ITEM_CACHE = new ConcurrentHashMap<>();

    static {
        for (BedWarsItem item : BedWarsItem.values()) {
            ITEM_CACHE.put(item.getName().toLowerCase(), item);
            ITEM_CACHE.put(item.name().toLowerCase(), item);
        }
    }

    BedWarsItem(String name, BedShop shop, BedOre ore, ItemStack stack, int price) {
        this(name, shop, ore, stack, price, asList(RoomType.CASUAL, RoomType.RANKED), new ArrayList<>(), new ArrayList<>());
    }

    BedWarsItem(String name, BedShop shop, BedOre ore, ItemStack stack, int price, List<String> lore) {
        this(name, shop, ore, stack, price, asList(RoomType.CASUAL, RoomType.RANKED), lore, new ArrayList<>());
    }

    BedWarsItem(String name, BedShop shop, BedOre ore, ItemStack stack, int price, List<RoomType> types, List<String> lore) {
        this(name, shop, ore, stack, price, types, lore, new ArrayList<>());
    }

    private static final Map<BedWarsItem, Integer> PICKAXE_LEVELS = Map.of(
            TOOLS_WOOD_PICKAXE, 0,
            TOOLS_IRON_PICKAXE, 1,
            TOOLS_GOLD_PICKAXE, 2,
            TOOLS_DIAMOND_PICKAXE, 3
    );

    private static final Map<BedWarsItem, Integer> AXE_LEVELS = Map.of(
            TOOLS_WOOD_AXE, 0,
            TOOLS_IRON_AXE, 1,
            TOOLS_GOLD_AXE, 2,
            TOOLS_DIAMOND_AXE, 3
    );

    private static final List<BedWarsItem> PICKAXES = List.of(
            TOOLS_WOOD_PICKAXE,
            TOOLS_IRON_PICKAXE,
            TOOLS_GOLD_PICKAXE,
            TOOLS_DIAMOND_PICKAXE
    );

    private static final List<BedWarsItem> AXES = List.of(
            TOOLS_WOOD_AXE,
            TOOLS_IRON_AXE,
            TOOLS_GOLD_AXE,
            TOOLS_DIAMOND_AXE
    );

    public boolean isPickaxe() {
        return shop == BedShop.TOOLS && stack.getType().name().endsWith("_PICKAXE");
    }

    public boolean isAxe() {
        return shop == BedShop.TOOLS && stack.getType().name().endsWith("_AXE");
    }
    
    public int level() {
        return PICKAXE_LEVELS.getOrDefault(this, AXE_LEVELS.getOrDefault(this, -1));
    }

    public BedWarsItem nextLevel() {
        Integer level = PICKAXE_LEVELS.get(this);
        if (level != null && level + 1 < PICKAXES.size()) {
            return PICKAXES.get(level + 1);
        }
        level = AXE_LEVELS.get(this);
        if (level != null && level + 1 < AXES.size()) {
            return AXES.get(level + 1);
        }
        return null;
    }

    public static List<BedWarsItem> list() {
        return ITEM_CACHE.values().stream().distinct().toList();
    }

    public static List<BedWarsItem> list(BedShop shop) {
        return list().stream().filter(item -> item.getShop().equals(shop)).collect(Collectors.toList());
    }

    public static BedWarsItem of(String name) {
        return ITEM_CACHE.get(name.toLowerCase());
    }

    public static BedWarsItem of(ItemStack stack) {
        if (stack == null || stack.getType().equals(Material.AIR)) return null;

        return of(item -> item.getStack().getType().equals(stack.getType()));
    }

    public static BedWarsItem of(Predicate<BedWarsItem> filter) {
        return list().stream().filter(filter).findFirst().orElse(null);
    }

    public boolean isForbiddenKeep() {
        return name().contains("SWORD") || isAxe() || isPickaxe() || equals(UTIL_TRACKING);
    }

    public boolean hasFlag(BedItemFlag flag) {
        return this.flags.contains(flag);
    }

    public boolean isAvailableForMode(RoomType type) {
        if (type.equals(RoomType.CUSTOM)) return true;

        return types.contains(type);
    }

    public boolean isType(BedShop type) {
        return this.shop == type;
    }

    public boolean isColored() {
        return isType(BedShop.BLOCKS) && (this == BLOCKS_WOOL || this == BLOCKS_GLASS || this == BLOCK_CLAY);
    }

    public boolean isInferior(BedWarsItem item) {
        if (item == null) return false;

        return ordinal() <= item.ordinal();
    }
}
