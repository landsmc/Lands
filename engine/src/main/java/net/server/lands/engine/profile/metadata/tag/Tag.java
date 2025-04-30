package net.server.lands.engine.profile.metadata.tag;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;
import net.server.lands.engine.util.list.bukkit.ColorUtil;

import java.util.*;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum Tag {

    DEFAULT(TagBuilder.builder().name("Membro").prefix("§7").order("Z").color(ChatColor.GRAY.name()).category(TagCategory.NONE).build()),

    /* Colored Tags */
    RED(TagBuilder.color("Vermelho", "N", "§c§lV §r§c", ChatColor.RED)),
    BLUE(TagBuilder.color("Azul", "P", "§9§lA §r§9", ChatColor.BLUE)),
    PINK(TagBuilder.color("Rosa", "Q", "§d§lR §r§d", ChatColor.LIGHT_PURPLE)),
    ORANGE(TagBuilder.color("Laranja", "R", "§6§lL §r§6", ChatColor.GOLD)),
    YELLOW(TagBuilder.color("Amarelo", "S", "§e§lA §r§e", ChatColor.YELLOW)),
    GREEN(TagBuilder.color("Verde", "T", "§a§lV §r§a", ChatColor.GREEN)),
    AQUA(TagBuilder.color("Ciano", "U", "§b§lC §r§b", ChatColor.AQUA)),
    GRAY(TagBuilder.color("Cinza", "V", "§8§lC §r§8", ChatColor.GRAY)),
    MASKED(TagBuilder.color("Camuflado", "W", "§7§k", ChatColor.MAGIC)),
    SPECTATOR(TagBuilder.color("Espectador", "X", "§7", ChatColor.GRAY)),

    /* Vip Tags */
    PRO(TagBuilder.vip("Pro", "§6§lPRO §r§6", "Y", GroupType.PRO, ChatColor.GOLD, new ArrayList<>(), -1)),
    LANDS(TagBuilder.vip("Lands", "§d§lLANDS §r§d", "X", GroupType.LANDS, ChatColor.LIGHT_PURPLE, new ArrayList<>(), -1)),

    AURA(TagBuilder.exclusive("Aura", "§5§lAURA §r§5", "Q", GroupType.AURA, ChatColor.DARK_PURPLE, new ArrayList<>())),
    BETA(TagBuilder.exclusive("Beta", "§1§lBETA §r§1", "P", GroupType.BETA, ChatColor.DARK_BLUE, new ArrayList<>())),

    /* Special Tags */
    TIKTOK(TagBuilder.exclusive("Tiktok", "§b§lTIKTOK §r§b", "O", GroupType.TIKTOK, ChatColor.AQUA, new ArrayList<>())),
    STREAM(TagBuilder.exclusive("Stream", "§b§lSTREAM §r§b", "N", GroupType.STREAM, ChatColor.AQUA, new ArrayList<>())),
    YOUTUBER(TagBuilder.exclusive("YouTuber", "§b§lYT §r§b", "M", GroupType.YOUTUBER, ChatColor.AQUA, new ArrayList<>())),

    /* Staff Tags */
    HELPER(TagBuilder.staff("Helper", "§9§lHELPER §r§9", "L", GroupType.HELPER, ChatColor.BLUE, new ArrayList<>())),
    PRIME(TagBuilder.staff("Prime", "§3§lPRIME §r§3", "K", GroupType.PRIME, ChatColor.DARK_AQUA, new ArrayList<>())),
    STUDIO(TagBuilder.staff("Studio", "§3§lSTUDIO §3", "J", GroupType.STUDIO, ChatColor.DARK_AQUA, new ArrayList<>())),
    BUILDER(TagBuilder.staff("Builder", "§3§lBUILDER §r§3", "I", GroupType.BUILDER, ChatColor.DARK_AQUA, new ArrayList<>())),
    TRIAL(TagBuilder.staff("Trial", "§5§lTRIAL §r§5", "H", GroupType.TRIAL, ChatColor.DARK_PURPLE, new ArrayList<>())),
    MOD(TagBuilder.staff("Mod", "§5§lMOD §r§5", "G", GroupType.MOD, ChatColor.DARK_PURPLE, new ArrayList<>())),
    MOD_PLUS(TagBuilder.staff("Mod+", "§5§lMOD§5+ §r§5", "F", GroupType.MOD_PLUS, ChatColor.DARK_PURPLE, new ArrayList<>())),
    ADMIN(TagBuilder.staff("Admin", "§4§lADMIN §r§4", "E", GroupType.ADMIN, ChatColor.DARK_RED, new ArrayList<>())),
    CEO(TagBuilder.staff("CEO", "§4§lCEO §r§4", "D", GroupType.CEO, ChatColor.DARK_RED, new ArrayList<>()));

    private final TagBuilder builder;

    public static Tag getColored(ChatColor color) {
        String colorName = ColorUtil.getColorName(color);

        return Arrays.stream(values())
                .filter(tag -> tag.getCategory().equals(TagCategory.COLORED) && tag.getName().equalsIgnoreCase(colorName))
                .findFirst()
                .orElse(null);
    }

    public static List<Tag> getOrderedTags() {
        return Stream.of(values())
                .filter(tag -> !tag.getCategory().equals(TagCategory.COLORED))
                .sorted((a, b) -> a.getOrder().compareToIgnoreCase(b.getOrder()))
                .toList();
    }

    public String getName() {
        return builder.getName();
    }

    public String getId() {
        return builder.getId();
    }

    public GroupType getGroup() {
        return builder.getGroup();
    }

    public String getPrefix() {
        return builder.getPrefix();
    }

    public String getOrder() {
        return builder.getOrder();
    }

    public TagCategory getCategory() {
        return builder.getCategory();
    }

    public String getPermission() {
        return builder.getPermission();
    }

    public ChatColor getColor() {
        return builder.getColor();
    }

    public List<String> getAliases() {
        return builder.getAliases();
    }

    public String getColoredName() {
        return getColor() + getName();
    }

}
