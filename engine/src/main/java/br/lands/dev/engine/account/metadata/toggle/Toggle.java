package br.lands.dev.engine.account.metadata.toggle;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.account.metadata.tag.prefix.TagPrefix;

@Getter
@Setter
public class Toggle {

    /* Normal Toggles */
    private TagPrefix tagPrefix = TagPrefix.DEFAULT;

    private boolean directEnabled = true;

    private boolean confirmHubEnabled = true, viewStatsEnabled = true;

    private boolean partyInviteEnabled = true, friendRequestEnabled = true;
    private boolean clanTagEnabled = true, clanInviteEnabled = true, clanChatEnabled = true;

    /* VIP Toggles */
    private boolean joinMessageEnabled = true, chatMessagesEnabled = true;

    /* Staff Toggles */
    private boolean commandLogsEnabled = true, staffChatEnabled = false, staffChatMessagesEnabled = true;

    private boolean autoVanishEnabled = false;
    private boolean seeVanishUsers = true;

    private boolean buildEnabled = false, reportNotifyEnabled = true;
}
