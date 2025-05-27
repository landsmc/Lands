package br.lands.dev.engine.bukkit.event.list.clan;

import lombok.AllArgsConstructor;
import lombok.Getter;
import br.lands.dev.engine.api.clan.Clan;
import br.lands.dev.engine.api.clan.metadata.tag.builder.ClanTagBuilder;
import br.lands.dev.engine.bukkit.event.EventHandler;

@Getter
@AllArgsConstructor
public class ClanTagChangeEvent extends EventHandler {

    private final Clan clan;
    private final ClanTagBuilder old, tag;
}
