package br.lands.dev.engine.api.arcade.objects.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.assets.ArcadeAssets;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomType;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.type.builder.ArcadeTypeBuilder;
import br.lands.dev.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.Material;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;

@Getter
@RequiredArgsConstructor
public enum ArcadeType {

    NONE(ArcadeTypeBuilder.builder().build()),

    /* BedWars Modes */
    BEDWARS_SOLO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Solo")
            .iconId("BED")
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_DUO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Duplas")
            .iconId("BED")
            .slot(Slot.DUO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_TRIO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Trios")
            .iconId("BED")
            .slot(Slot.TRIO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_QUARTET(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Quartetos")
            .iconId("BED")
            .slot(Slot.QUARTET)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_VERSUS_SOLO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("1v1")
            .iconId("BED")
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_VERSUS_DUO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("2v2")
            .iconId("BED")
            .slot(Slot.DUO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_VERSUS_TRIO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("3v3")
            .iconId("BED")
            .slot(Slot.TRIO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_VERSUS_QUARTET(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("4v4")
            .iconId("BED")
            .slot(Slot.QUARTET)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),
    BEDWARS_RANKED_SOLO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Solo")
            .iconId("BED")
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.RANKED))
            .build()),
    BEDWARS_RANKED_DUO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Dupla")
            .iconId("BED")
            .slot(Slot.DUO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.RANKED))
            .build()),
    BEDWARS_RANKED_TRIO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Trio")
            .iconId("BED")
            .slot(Slot.TRIO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.RANKED))
            .build()),
    BEDWARS_RANKED_QUARTET(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Quarteto")
            .iconId("BED")
            .slot(Slot.QUARTET)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.RANKED))
            .build()),
    BEDWARS_EVENT_EXPLOSIVE_SOLO(ArcadeTypeBuilder.builder()
            .server(ServerType.BEDWARS)
            .name("Explosivo")
            .iconId("BED")
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.FALL_DAMAGE))
            .types(singletonList(RoomType.CASUAL))
            .build()),

    /* Aquatic Modes */
    AQUATIC_SOLO(ArcadeTypeBuilder.builder()
            .name("Aquatic 1v1")
            .onlySlotName(true)
            .iconId("WATER_BUCKET")
            .server(ServerType.AQUATIC)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.NON_FULL_NAME))
            .build()),
    AQUATIC_DUO(ArcadeTypeBuilder.builder()
            .name("Aquatic 2v2")
            .onlySlotName(true)
            .iconId("WATER_BUCKET")
            .server(ServerType.AQUATIC)
            .slot(Slot.DUO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.NON_FULL_NAME))
            .build()),

    /* PvP Modes */
    PVP_ARENA(ArcadeTypeBuilder.builder()
            .name("Arena")
            .iconId("IRON_CHESTPLATE")
            .server(ServerType.PVP)
            .flags(singletonList(ArcadeFlag.NOT_PULL_PARTY))
            .build()),
    PVP_FPS(ArcadeTypeBuilder.builder()
            .name("FPS")
            .iconId("GLASS")
            .server(ServerType.PVP)
            .flags(singletonList(ArcadeFlag.NOT_PULL_PARTY))
            .build()),
    PVP_LAVA(ArcadeTypeBuilder.builder()
            .name("Lava")
            .iconId("LAVA_BUCKET")
            .server(ServerType.PVP)
            .flags(singletonList(ArcadeFlag.NOT_PULL_PARTY))
            .build()),

    /* Practice Modes */
    PRACTICE_UHC_1V1(ArcadeTypeBuilder.builder()
            .name("UHC")
            .iconId("FISHING_ROD")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.MENU_CUSTOM))
            .base64(ArcadeAssets.PRACTICE_UHC_1V1_DATA)
            .lore(asList(
                    "§7Mate o seu oponente",
                    "§7e torne-se o vencedor!"
            ))
            .build()),
    PRACTICE_SUMO_1V1(ArcadeTypeBuilder.builder()
            .name("Sumô")
            .iconId("APPLE")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.NOT_WITHDRAW, ArcadeFlag.WITHOUT_MOVING_STARTING))
            .lore(asList(
                    "§7Seja o último de pé",
                    "§7e vença a partida!"
            ))
            .build()),
    PRACTICE_BOXING_1V1(ArcadeTypeBuilder.builder()
            .name("Boxing")
            .iconId("DIAMOND_SWORD")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .lore(asList(
                    "§7Atinja a marca de 100 hits",
                    "§7e vença a partida!"
            ))
            .flags(asList(ArcadeFlag.NOT_WITHDRAW, ArcadeFlag.DAMAGE, ArcadeFlag.ONLY_PLAYER_DAMAGE, ArcadeFlag.NOT_DROP))
            .build()),
    PRACTICE_THE_BRIDGE_1V1(ArcadeTypeBuilder.builder()
            .name("The Bridge")
            .iconId("STAINED_CLAY")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.NON_BUILD_SPAWN, ArcadeFlag.BUILD, ArcadeFlag.CABIN, ArcadeFlag.MENU_CUSTOM, ArcadeFlag.NOT_DROP))
            .base64(ArcadeAssets.PRACTICE_THE_BRIDGE_DATA)
            .lore(asList(
                    "§7Marque 3 pontos na ilha inimiga",
                    "§7e torne-se o vencedor!"
            ))
            .build()),
    PRACTICE_GLADIATOR_1V1(ArcadeTypeBuilder.builder()
            .name("Gladiator")
            .iconId("IRON_FENCE")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.MENU_CUSTOM))
            .base64(ArcadeAssets.PRACTICE_GLADIATOR_DATA)
            .lore(asList(
                    "§7Mate o seu oponente",
                    "§7e torne-se o vencedor!"
            ))
            .build()),
    PRACTICE_POT_PVP_1V1(ArcadeTypeBuilder.builder()
            .name("Pot PvP")
            .iconId("POTION")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.MENU_CUSTOM))
            .base64(ArcadeAssets.PRACTICE_POT_PVP_DATA)
            .lore(asList(
                    "§7Mate o seu oponente",
                    "§7e torne-se o vencedor!"
            ))
            .build()),
    PRACTICE_BED_SUMO_1V1(ArcadeTypeBuilder.builder()
            .name("Bed Sumô")
            .iconId("WATER_LILY")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.NON_BUILD_SPAWN, ArcadeFlag.NOT_DROP, ArcadeFlag.NOT_WITHDRAW, ArcadeFlag.WITHOUT_MOVING_STARTING))
            .lore(asList(
                    "§7Destrua a cama inimiga",
                    "§73x e torne-se o vencedor!"
            ))
            .build()),
    PRACTICE_PEARL_FIGHT_1V1(ArcadeTypeBuilder.builder()
            .name("Pearl Fight")
            .iconId("ENDER_PEARL")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.NON_BUILD_SPAWN, ArcadeFlag.NOT_WITHDRAW, ArcadeFlag.ONLY_PLAYER_DAMAGE, ArcadeFlag.NON_BLOCK_BREAK_NOTIFY, ArcadeFlag.NOT_DROP))
            .lore(asList(
                    "§7Você tem 3 vidas,",
                    "§7se perder todas, já era!"
            ))
            .build()),
    PRACTICE_SOUP_1V1(ArcadeTypeBuilder.builder()
            .name("Sopa")
            .iconId("MUSHROOM_SOUP")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(singletonList(ArcadeFlag.DAMAGE))
            .lore(asList(
                    "§7Mate o seu oponente",
                    "§7e torne-se o vencedor!"
            ))
            .build()),
    PRACTICE_SOUP_2V2(ArcadeTypeBuilder.builder()
            .name("Sopa")
            .iconId("MUSHROOM_SOUP")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .flags(singletonList(ArcadeFlag.DAMAGE))
            .lore(asList(
                    "§7Mate os oponentes",
                    "§7e vença com seu time!"
            ))
            .build()),
    PRACTICE_SIMULATOR_1V1(ArcadeTypeBuilder.builder()
            .name("Simulator")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.MENU_CUSTOM))
            .base64(ArcadeAssets.PRACTICE_SIMULATOR_1V1_DATA)
            .lore(asList(
                    "§7O Simulator 1v1 é um modo de combate",
                    "§7entre 2 jogadores, onde ambos",
                    "§7podem usar kits."
            ))
            .build()),
    PRACTICE_SIMULATOR_2V2(ArcadeTypeBuilder.builder()
            .name("Simulator")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.MENU_CUSTOM))
            .base64(ArcadeAssets.PRACTICE_SIMULATOR_2V2_DATA)
            .lore(asList(
                    "§7O Simulator 2v2 é um modo de combate",
                    "§7entre 4 jogadores, onde ambos",
                    "§7podem usar kits."
            ))
            .build()),
    PRACTICE_FIREBALL_1V1(ArcadeTypeBuilder.builder()
            .name("Fireball Fight")
            .iconId("FIREBALL")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.MENU_CUSTOM, ArcadeFlag.NOT_DROP, ArcadeFlag.NON_BLOCK_BREAK_NOTIFY, ArcadeFlag.NON_BUILD_SPAWN))
            .base64(ArcadeAssets.PRACTICE_FIREBALL_DATA)
            .lore(asList(
                    "§7Destrua a cama inimiga,",
                    "§7e derrote seu oponente."
            ))
            .build()),
    PRACTICE_FIREBALL_2V2(ArcadeTypeBuilder.builder()
            .name("Fireball Fight")
            .iconId("FIREBALL")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.MENU_CUSTOM, ArcadeFlag.NOT_DROP, ArcadeFlag.NON_BLOCK_BREAK_NOTIFY, ArcadeFlag.NON_BUILD_SPAWN))
            .base64(ArcadeAssets.PRACTICE_FIREBALL_DATA)
            .lore(asList(
                    "§7Destrua a cama inimiga,",
                    "§7e derrote seus oponentes."
            ))
            .build()),
    PRACTICE_BED_FIGHT_1V1(ArcadeTypeBuilder.builder()
            .name("Bed Fight")
            .iconId("BED")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.NON_BUILD_SPAWN, ArcadeFlag.NOT_DROP))
            .base64(ArcadeAssets.PRACTICE_BED_FIGHT_DATA)
            .lore(asList(
                    "§7Destrua a cama inimiga,",
                    "§7e derrote seu oponente."
            ))
            .build()),
    PRACTICE_BED_FIGHT_2V2(ArcadeTypeBuilder.builder()
            .name("Bed Fight")
            .iconId("BED")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.BUILD, ArcadeFlag.NON_BUILD_SPAWN, ArcadeFlag.NOT_DROP))
            .lore(asList(
                    "§7Destrua a cama inimiga,",
                    "§7e derrote seus oponentes."
            ))
            .build()),
    PRACTICE_CHAMBER_1V1(ArcadeTypeBuilder.builder()
            .name("Chamber")
            .iconId("ARROW")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.NOT_DROP))
            .lore(asList(
                    "§7A cada morte,",
                    "§7você marcará."
            ))
            .build()),
    PRACTICE_CHAMBER_2V2(ArcadeTypeBuilder.builder()
            .name("Chamber")
            .iconId("ARROW")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .lore(asList(
                    "§7A cada morte,",
                    "§7você marcará."
            ))
            .flags(asList(ArcadeFlag.DAMAGE, ArcadeFlag.NOT_DROP))
            .build()),
    PRACTICE_SKY_WARS_1V1(ArcadeTypeBuilder.builder()
            .name("Sky Wars")
            .iconId("BOW")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .lore(asList(
                    "§7A cada morte,",
                    "§7você marcará."
            ))
            .build()),
    PRACTICE_SKY_WARS_2V2(ArcadeTypeBuilder.builder()
            .name("Sky Wars")
            .iconId("BOW")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .lore(asList(
                    "§7A cada morte,",
                    "§7você marcará."
            ))
            .build()),
    PRACTICE_SKY_WARS_3V3(ArcadeTypeBuilder.builder()
            .name("Sky Wars")
            .iconId("BOW")
            .server(ServerType.PRACTICE)
            .slot(Slot.TRIO)
            .lore(asList(
                    "§7A cada morte,",
                    "§7você marcará."
            ))
            .build());

    private final ArcadeTypeBuilder builder;

    private static final Map<String, ArcadeType> arcadeCache = new HashMap<>();

    static {
        for (ArcadeType arcade : values())
            arcadeCache.put(arcade.name().toLowerCase(), arcade);
    }

    public static List<ArcadeType> list(Predicate<ArcadeType> condition) {
        return arcadeCache.values()
                .stream()
                .filter(condition)
                .distinct()
                .sorted(Comparator.comparing(ArcadeType::getName))
                .collect(Collectors.toList());
    }

    public static ArcadeType fromName(String name) {
        return list(arcade -> arcade.getName() != null && (arcade.getNameNonSlot().equalsIgnoreCase(name) || arcade.getName().equalsIgnoreCase(name) || arcade.name().equalsIgnoreCase(name)))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public static List<ArcadeType> fromServer(ServerType server) {
        return fromServer(server, true);
    }

    public static List<ArcadeType> fromServer(ServerType server, boolean withSimilar) {
        List<ArcadeType> arcades = list(arcade -> arcade.getServer() == server);

        if (!withSimilar) {
            Map<String, ArcadeType> uniqueArcades = new HashMap<>();

            for (ArcadeType arcade : arcades) {
                uniqueArcades.putIfAbsent(arcade.getNameNonSlot().toLowerCase(), arcade);
            }

            return new ArrayList<>(uniqueArcades.values());
        }

        arcades.sort(Comparator.comparing(ArcadeType::getName));

        return arcades;
    }

    public static List<ArcadeType> fromServer(ServerType server, boolean withSimilar, Slot slot) {
        List<ArcadeType> arcades = list(arcade -> arcade.getServer() == server && arcade.getSlot().equals(slot));

        if (!withSimilar) {
            Map<String, ArcadeType> uniqueArcades = new HashMap<>();

            for (ArcadeType arcade : arcades) {
                uniqueArcades.putIfAbsent(arcade.getNameNonSlot().toLowerCase(), arcade);
            }

            return new ArrayList<>(uniqueArcades.values());
        }

        arcades.sort(Comparator.comparing(ArcadeType::getName));

        return arcades;
    }

    public static List<ArcadeType> getSimilarArcades(ArcadeType arcade) {
        return list(search -> search.getName() != null && search.getName().equalsIgnoreCase(arcade.getName()));
    }

    public static ArcadeType getArcadeWithSlot(String name, Slot slot) {
        return list(arcade -> arcade.getName() != null && arcade.getName().equalsIgnoreCase(name) && arcade.getSlot().equals(slot))
                .stream().findFirst().orElse(null);
    }

    public static ArcadeType getArcadeWithSlotAndServer(Slot slot, ServerType server) {
        return list(arcade -> arcade.getServer().equals(server) && arcade.getSlot().equals(slot))
                .stream().findFirst().orElse(null);
    }

    public boolean isSimilar(ArcadeType another) {
        return another.getNameNonSlot().equalsIgnoreCase(getNameNonSlot());
    }

    public String id() {
        return getServer().getName().toLowerCase() + "-" + name().toLowerCase() + "-" + getSlot().name().toLowerCase();
    }

    /* Métodos do Builder */

    public String getName() {
        return builder.getName();
    }

    public String getNameNonSlot() {
        return name().replaceAll("_[0-9]+V[0-9]+$", "");
    }

    public String getFullName() {
        return getName() + (getSlot() != Slot.NONE ? " " + getSlot().getTag() : "");
    }

    public String getOnlyName() {
        String name = getNameNonSlot();

        String[] parts = name.split("_");

        return parts.length > 2 ? parts[1] + parts[2] : parts.length > 1 ? parts[1] : parts[0];
    }

    public ServerType getServer() {
        return builder.getServer();
    }

    public String getIconId() {
        return builder.getIconId();
    }

    public Material getIcon() {
        return Optional.ofNullable(Material.matchMaterial(getIconId())).orElse(Material.WEB);
    }

    public String getBase64() {
        return builder.getBase64();
    }

    public Slot getSlot() {
        return builder.getSlot();
    }

    public List<Slot> getSlots() {
        List<ArcadeType> similar = getSimilarArcades(this);

        return similar.stream()
                .map(ArcadeType::getSlot)
                .sorted(Comparator.comparingInt(Enum::ordinal))
                .collect(Collectors.toList());
    }

    public List<RoomType> getTypes() {
        return builder.getTypes();
    }

    public List<String> getLore() {
        return builder.getLore();
    }

    public List<ArcadeFlag> getFlags() {
        return builder.getFlags();
    }

    public boolean hasFlag(ArcadeFlag flag) {
        return getFlags().contains(flag);
    }

    public int getPlayingNow() {
        return Engine.getArcadeData().getCurrentPlayers(this);
    }
}
