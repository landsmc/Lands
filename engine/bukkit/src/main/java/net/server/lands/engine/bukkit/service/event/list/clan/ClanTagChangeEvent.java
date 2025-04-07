package net.server.lands.engine.bukkit.service.event.list.clan;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.api.clan.Clan;
import net.server.lands.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import net.server.lands.engine.bukkit.service.event.EventHandler;

@Getter
@AllArgsConstructor
public class ClanTagChangeEvent extends EventHandler {

    private final Clan clan;
    private final ClanTagBuilder old, tag;
}
