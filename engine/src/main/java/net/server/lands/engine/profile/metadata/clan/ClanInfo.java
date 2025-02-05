package net.server.lands.engine.profile.metadata.clan;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.clan.metadata.tag.ClanTag;
import net.server.lands.engine.profile.metadata.clan.display.ClanDisplay;

import java.util.UUID;

@Getter
@Setter
public class ClanInfo {

    private UUID clanId = Constant.CONSOLE_ID;

    private ClanDisplay display = ClanDisplay.ALL;

    private ClanTag clanTag = new ClanTag();
}
