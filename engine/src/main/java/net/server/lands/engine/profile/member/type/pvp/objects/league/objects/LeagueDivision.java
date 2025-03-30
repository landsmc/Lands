package net.server.lands.engine.profile.member.type.pvp.objects.league.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LeagueDivision {

    NONE(""),
    THREE("III"),
    TWO("II"),
    ONE("I");

    private final String id;
}
