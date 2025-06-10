package br.lands.dev.engine.bukkit.util.title.account.handler;

import br.lands.dev.engine.api.title.Title;
import br.lands.dev.engine.bukkit.util.title.account.TitleInfo;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TitleHandler {

    private static final Map<UUID, TitleInfo> titles = Collections.synchronizedMap(new HashMap<>());

    public static void handleUpdate() {

        for (TitleInfo info : titles.values()) {

            if (!info.canRun()) {
                info.destroy();
                continue;
            }

            info.update();
        }
    }

    public static void handleTitleUpdates() {

        for (TitleInfo info : titles.values()) {

            if (info.canRun())
                info.updateTitle();
        }
    }

    public static void save(Player player, Title title) {

        remove(player);

        if (!title.isEmpty()) {
            TitleInfo info = new TitleInfo(player.getUniqueId(), title);

            info.build();

            titles.put(player.getUniqueId(), info);
        }
    }

    public static void remove(Player player) {
        TitleInfo info = titles.get(player.getUniqueId());

        if (info != null) {
            info.destroy();

            titles.remove(player.getUniqueId());
        }
    }
}
