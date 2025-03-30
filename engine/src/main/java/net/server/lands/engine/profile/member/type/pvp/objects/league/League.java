package net.server.lands.engine.profile.member.type.pvp.objects.league;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.profile.member.type.pvp.objects.league.objects.LeagueDivision;
import net.server.lands.engine.profile.member.type.pvp.objects.league.objects.LeagueType;

@Getter
@Setter
public class League {

    private LeagueType league = LeagueType.NONE;
    private LeagueDivision division = LeagueDivision.NONE;

    private int xp = 0;
}
