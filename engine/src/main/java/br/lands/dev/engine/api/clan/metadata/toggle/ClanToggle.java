package br.lands.dev.engine.api.clan.metadata.toggle;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.api.clan.metadata.tag.enums.ClanTagStyle;

@Getter
@Setter
public class ClanToggle {

    private ClanTagStyle style = ClanTagStyle.FIXED;

    private boolean invitesEnabled = true;

}
