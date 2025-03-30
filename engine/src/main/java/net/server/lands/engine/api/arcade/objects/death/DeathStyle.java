package net.server.lands.engine.api.arcade.objects.death;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.Engine;

import java.util.Collections;
import java.util.List;

import static java.util.Arrays.asList;

@Getter
@AllArgsConstructor
public enum DeathStyle {

    NONE("Nenhum", Collections.emptyList(), Collections.emptyList()),
    ENTITY("Entidade", asList(
            "morreu",
            "faleceu",
            "foi de F"
    ), asList(
            "foi morto por",
            "foi derrotado por",
            "morreu para",
            "não aguentou"
    )),
    VOID("Vázio", asList(
            "caiu no void",
            "foi absorvido pelo void",
            "sucumbiu no void",
            "tropeçou e caiu no void",
            "tentou nadar no void"
    ), asList(
            "foi arremessado direto pro void por",
            "foi jogado no void por"
    )),
    FALL("Queda", asList(
            "morreu de queda",
            "caiu e morreu"
    ), asList(
            "foi arremessado direto pro chão por",
            "foi jogado no chão por"
    )),
    WATER("Água", asList(
            "caiu na água",
            "caiu e se afogou"
    ), asList(
            "foi jogado na água por",
            "foi afogado por"
    ));

    private final String name;
    private final List<String> uniqueMessages, diedByMessages;

    public String getRandomUniqueMessage() {
        if (uniqueMessages.isEmpty()) return "UNKNOWN";

        return uniqueMessages.get(Engine.getRandom().nextInt(uniqueMessages.size()));
    }

    public String getRandomDiedByMessage() {
        if (diedByMessages.isEmpty()) return "UNKNOWN";

        return diedByMessages.get(Engine.getRandom().nextInt(diedByMessages.size()));
    }
}
