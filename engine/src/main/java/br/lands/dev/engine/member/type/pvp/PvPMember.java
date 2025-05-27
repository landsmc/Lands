package br.lands.dev.engine.member.type.pvp;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.member.Member;
import br.lands.dev.engine.member.type.pvp.objects.PvPMetadata;
import br.lands.dev.engine.member.type.pvp.objects.league.League;
import br.lands.dev.engine.member.type.pvp.objects.league.objects.LeagueDivision;
import br.lands.dev.engine.member.type.pvp.objects.league.objects.LeagueType;
import br.lands.dev.engine.member.type.pvp.objects.stats.DefaultStats;
import br.lands.dev.engine.member.type.pvp.objects.stats.LavaStats;

import java.util.UUID;

public class PvPMember extends Member {

    private PvPMetadata metadata;

    public PvPMember(UUID id) {
        super(id);

        this.metadata = new PvPMetadata();

        addStats(
                new DefaultStats(ArcadeType.PVP_ARENA),
                new DefaultStats(ArcadeType.PVP_FPS),
                new LavaStats()
        );
    }

    @Override
    public void save(String... fields) {
        for (String field : fields) {
            Engine.getPvpData().update(this, field);
        }
    }

    // Metadata
    public void updateMetadata(PvPMetadata metadata) {
        this.metadata = metadata;
        save("metadata");
    }

    // League
    public League getLeagueData() {
        return metadata.getLeague();
    }

    public LeagueType getLeague() {
        return getLeagueData().getLeague();
    }

    public LeagueDivision getLeagueDivision() {
        return getLeagueData().getDivision();
    }

    public String getLeagueName() {
        return getLeague().getColoredSymbol()
                + " "
                + getLeague().getName()
                + getLeagueDivision().getId();
    }

    public String getLeagueColoredSymbol() {
        return getLeague().getColoredSymbol() + getLeagueDivision().getId();
    }

    public int getXp() {
        return getLeagueData().getXp();
    }

    public void setXp(int xp) {
        getLeagueData().setXp(xp);
        updateMetadata(metadata);
    }

    public void addXp(int xp) {
        if (xp > 0) {
            getLeagueData().setXp(getXp() + xp);

            // Verificar divisão
            LeagueDivision nextDivision = LeagueType.getNextDivision(getLeague(), getLeagueDivision(), getXp());

            if (nextDivision != null)
                getLeagueData().setDivision(nextDivision);

            // Verificar liga
            LeagueType nextLeague = LeagueType.getNextLeague(getLeague(), getXp());

            if (nextLeague != null)
                getLeagueData().setLeague(nextLeague);

            updateMetadata(metadata);
        }
    }

    public void removeXp(int xp) {
        if (xp > 0 && getXp() >= xp)
            setXp(getXp() - xp);
    }
}
