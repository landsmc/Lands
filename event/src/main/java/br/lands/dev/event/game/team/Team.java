package br.lands.dev.event.game.team;

import br.lands.dev.engine.api.arcade.objects.room.team.preset.TeamPresetType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Team extends br.lands.dev.engine.api.arcade.objects.room.team.Team
{

    private boolean unlocked = false;

    public Team(TeamPresetType preset)
    {
        super(preset.getName(), preset.getId(), preset.getColor(), preset.getRgb(), null, null, 2);
    }
}
