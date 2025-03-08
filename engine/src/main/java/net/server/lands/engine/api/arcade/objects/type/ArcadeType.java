package net.server.lands.engine.api.arcade.objects.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.type.builder.ArcadeTypeBuilder;
import net.server.lands.engine.api.arcade.objects.type.builder.enums.ArcadeFlag;
import net.server.lands.engine.server.enums.ServerType;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;

@Getter
@RequiredArgsConstructor
public enum ArcadeType {

    NONE(ArcadeTypeBuilder.builder().build()),

    /* Practice Modes */
    PRACTICE_SIMULATOR_1V1(ArcadeTypeBuilder.builder()
            .name("Simulator")
            .server(ServerType.PRACTICE)
            .slot(Slot.SOLO)
            .flags(singletonList(ArcadeFlag.MENU_CUSTOM))
            .lore(asList(
                    "§7O Simulator é um modo de combate",
                    "§7entre 2 jogadores, onde ambos",
                    "§7podem usar kits."
            ))
            .build()),
    PRACTICE_SIMULATOR_2V2(ArcadeTypeBuilder.builder()
            .name("Simulator")
            .server(ServerType.PRACTICE)
            .slot(Slot.DUO)
            .flags(singletonList(ArcadeFlag.MENU_CUSTOM))
            .lore(asList(
                    "§7O Simulator é um modo de combate",
                    "§7entre 2 jogadores, onde ambos",
                    "§7podem usar kits."
            ))
            .build()),
    ;

    private final ArcadeTypeBuilder builder;

    public static ArcadeType fromName(String name) {
        return Arrays.stream(values())
                .filter(arcade -> arcade.name().equalsIgnoreCase(name) || arcade.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static List<ArcadeType> fromServer(ServerType server) {
        return Arrays.stream(values())
                .filter(arcade -> arcade.getServer().equals(server))
                .collect(Collectors.toList());
    }

    public String id() {
        return getServer().getName().toLowerCase() + "-" + getName().toLowerCase();
    }

    /* Métodos do Builder */
    public String getName() {
        return builder.getName();
    }

    public ServerType getServer() {
        return builder.getServer();
    }

    public String getIconId() {
        return builder.getIconId();
    }

    public Slot getSlot() {
        return builder.getSlot();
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
