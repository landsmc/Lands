package net.server.lands.engine.profile.metadata.tag;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.profile.metadata.tag.builder.TagBuilder;
import net.server.lands.engine.profile.metadata.tag.builder.enums.TagCategory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@AllArgsConstructor
public enum Tag {

    DEFAULT(TagBuilder.builder().name("Membro").prefix("§7").order("Z").color(ChatColor.GRAY.name()).category(TagCategory.NONE).build()),

    /* Colored Tags */
    RED(TagBuilder.color("Vermelho", "§c§lV §r§c", ChatColor.RED)),
    BLUE(TagBuilder.color("Azul", "§9§lA §r§9", ChatColor.BLUE)),
    PINK(TagBuilder.color("Rosa", "§d§lR §r§d", ChatColor.LIGHT_PURPLE)),
    ORANGE(TagBuilder.color("Laranja", "§6§lL §r§6", ChatColor.GOLD)),
    YELLOW(TagBuilder.color("Amarelo", "§e§lA §r§e", ChatColor.YELLOW)),
    GREEN(TagBuilder.color("Verde", "§a§lV §r§a", ChatColor.GREEN)),
    AQUA(TagBuilder.color("Ciano", "§b§lC §r§b", ChatColor.AQUA)),
    GRAY(TagBuilder.color("Cinza", "§8§lC §r§8", ChatColor.GRAY)),
    MASKED(TagBuilder.color("Camuflado", "§7§k", ChatColor.MAGIC)),
    SPECTATOR(TagBuilder.color("Espectador", "§7", ChatColor.GRAY)),

    /* Vip Tags */
    PRO(TagBuilder.vip("Pro", "§6§lPRO §r§6", "L", GroupType.PRO, ChatColor.GOLD, new ArrayList<>(), -1)),
    LANDS(TagBuilder.vip("Lands", "§d§lLANDS §r§d", "K", GroupType.LANDS, ChatColor.LIGHT_PURPLE, new ArrayList<>(), -1)),
    AURA(TagBuilder.vip("Aura", "§5§lAURA §r§5", "J", GroupType.AURA, ChatColor.DARK_PURPLE, new ArrayList<>(), -1)),
    BETA(TagBuilder.vip("Beta", "§1§lBETA §r§1", "I", GroupType.BETA, ChatColor.DARK_BLUE, new ArrayList<>(), -1)),

    /* Special Tags */
    CREATOR(TagBuilder.vip("Creator", "§b§lCREATOR §r§b", "H", GroupType.CREATOR, ChatColor.AQUA, new ArrayList<>(), -1)),

    /* Staff Tags */
    HELPER(TagBuilder.staff("Helper", "§9§lHELPER §r§9", "G", GroupType.HELPER, ChatColor.BLUE, new ArrayList<>())),
    CREATOR_PLUS(TagBuilder.staff("Creator+", "§3§lCREATOR§3+ ", "G", GroupType.CREATOR_PLUS, ChatColor.DARK_AQUA, new ArrayList<>())),
    STUDIO(TagBuilder.staff("Studio", "§3§lSTUDIO §3", "F", GroupType.STUDIO, ChatColor.DARK_AQUA, new ArrayList<>())),
    BUILDER(TagBuilder.staff("Builder", "§3§lBUILDER §r§3", "E", GroupType.BUILDER, ChatColor.DARK_AQUA, new ArrayList<>())),
    TRIAL(TagBuilder.staff("Trial", "§5§lTRIAL §r§5", "D", GroupType.TRIAL, ChatColor.DARK_PURPLE, new ArrayList<>())),
    MOD(TagBuilder.staff("Mod", "§5§lMOD §r§5", "C", GroupType.MOD, ChatColor.DARK_PURPLE, new ArrayList<>())),
    MOD_PLUS(TagBuilder.staff("Mod+", "§5§lMOD§5+ §r§5", "B", GroupType.MOD_PLUS, ChatColor.DARK_PURPLE, new ArrayList<>())),
    DONO(TagBuilder.staff("Dono", "§4§lDONO §r§4", "A", GroupType.ADMIN, ChatColor.DARK_RED, new ArrayList<>())),
    ADMIN(TagBuilder.staff("Admin", "§4§lADMIN §r§4", "A", GroupType.ADMIN, ChatColor.DARK_RED, new ArrayList<>()));

    private final TagBuilder builder;

    public static Tag fromColor(String colorId) {
        return Arrays.stream(values())
                .filter(tag -> tag.name().equalsIgnoreCase(colorId))
                .findFirst()
                .orElse(null);
    }

    public static Tag getColored(ChatColor color) {
        return Arrays.stream(values())
                .filter(tag -> tag.getCategory().equals(TagCategory.COLORED) && tag.getColor().equals(color))
                .findFirst()
                .orElse(null);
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
