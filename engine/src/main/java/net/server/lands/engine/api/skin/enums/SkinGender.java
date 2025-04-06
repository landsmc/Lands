package net.server.lands.engine.api.skin.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum SkinGender {

    MALE("Masculino", ChatColor.BLUE),
    FEMALE("Feminino", ChatColor.LIGHT_PURPLE),
    UNISSEX("Unissex", ChatColor.YELLOW);

    private final String name;
    private final ChatColor color;

    public static SkinGender fromName(String name) {
        return Arrays.stream(values())
                .filter(gender -> gender.name().equalsIgnoreCase(name) || gender.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

   public String getColoredName() {
        return color + name;
   }
}
