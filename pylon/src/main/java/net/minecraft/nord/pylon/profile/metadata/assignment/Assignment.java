package net.minecraft.nord.pylon.profile.metadata.assignment;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Assignment {

    STAFF("Atribuído pela equipe"),
    CONSOLE("Atribuído pelo console"),
    AUTO("Automaticamente atribuído");

    private final String message;
}
