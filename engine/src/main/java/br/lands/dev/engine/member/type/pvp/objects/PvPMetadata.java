package br.lands.dev.engine.member.type.pvp.objects;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.member.type.pvp.objects.league.League;

@Getter
@Setter
public class PvPMetadata {

    private final League league = new League();
}
