package br.lands.dev.engine.account.metadata.clan;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Constant;
import br.lands.dev.engine.api.clan.metadata.tag.ClanTag;
import br.lands.dev.engine.account.metadata.clan.display.ClanDisplay;

import java.util.UUID;

@Getter
@Setter
public class ClanInfo {

    private UUID clanId = Constant.CONSOLE_ID;

    private ClanDisplay display = ClanDisplay.ALL;

    private ClanTag clanTag = new ClanTag();
}
