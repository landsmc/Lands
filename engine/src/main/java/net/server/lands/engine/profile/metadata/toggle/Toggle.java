package net.server.lands.engine.profile.metadata.toggle;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Toggle {

    /* Normal Toggles */
    private boolean directEnabled = true;

    /* Staff Toggles */
    private boolean commandLogsEnabled = true, staffChatEnabled = false, staffChatMessagesEnabled = true;

    private boolean autoVanishEnabled = false;

    private boolean buildEnabled = false, reportNotifyEnabled = true;
}
