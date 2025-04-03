package net.server.lands.engine.bukkit.service.menu.profile.friend.objects;

import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.friend.info.request.submit.FriendSubmit;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.TimeUtil;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public class FriendPendingMenu extends Menu {

    private final Profile profile;

    public FriendPendingMenu(Profile profile, Menu last) {
        super(profile.player(), "Pedidos pendentes", last, 5, 14);

        this.profile = profile;
    }

    @Override
    public void build() {
        clear();

        List<FriendSubmit> submits = new ArrayList<>(profile.getFriendSubmits());

        if (submits.isEmpty())
            addErrorButton(22, "§cNão há pedidos pendentes.");
        else
            page(submits, 10, (submit, slot) -> {
                Profile receiver = submit.getProfile();

                add(slot, Item.of(Material.SKULL_ITEM, 3, getColorByToggle(receiver.isOnline()) + receiver.getName(),
                                "",
                                "§7Data de envio: §f" + DateUtil.getSimpleDate(submit.getCreatedAt()),
                                "§7Expira em: §f" + TimeUtil.formatTime(submit.getExpiresAt(), TimeUtil.TimeFormat.SHORT),
                                "",
                                "§cClique para cancelar.")
                        .skullByBase64(receiver.getSkin().getValue())
                        .click(event -> {
                            close();
                            sound(MenuSound.DONE);

                            new ProfileCommandProcessMessage(profile.getId(), "amigo cancelar " + receiver.getName(), ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
                        }));
            });

        addBackButtons();

        show();
    }
}
