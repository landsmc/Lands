package br.lands.dev.engine.bukkit.menu.profile.friend.objects;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.friend.info.request.submit.FriendSubmit;
import br.lands.dev.engine.util.list.DateUtil;
import br.lands.dev.engine.util.list.TimeUtil;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public class FriendPendingMenu extends Menu {

    private final Account account;

    public FriendPendingMenu(Account account, Menu last) {
        super(account.player(), "Pedidos pendentes", last, 5, 14);

        this.account = account;
    }

    @Override
    public void build() {
        clear();

        List<FriendSubmit> submits = new ArrayList<>(account.getFriendSubmits());

        if (submits.isEmpty())
            addErrorButton(22, "§cNão há pedidos pendentes.");
        else
            page(submits, 10, (submit, slot) -> {
                Account receiver = submit.getProfile();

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

                            new ProfileCommandProcessMessage(account.getId(), "amigo cancelar " + receiver.getName(), ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
                        }));
            });

        addBackButtons();

        show();
    }
}
