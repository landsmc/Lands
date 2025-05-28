package br.lands.dev.engine.bukkit.menu.account.friend.objects;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.account.metadata.friend.info.request.FriendRequest;
import br.lands.dev.engine.util.list.DateUtil;
import br.lands.dev.engine.util.list.TimeUtil;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public class FriendReceivedMenu extends Menu {

    private final Account account;

    public FriendReceivedMenu(Account account, Menu last) {
        super(account.player(), "Pedidos recebidos", last, 5, 14);

        this.account = account;
    }

    @Override
    public void build() {
        clear();

        List<FriendRequest> requests = new ArrayList<>(account.getFriendRequests());

        if (requests.isEmpty())
            addErrorButton(22, "§cNão há pedidos recebidos.");
        else
            page(requests, 10, (request, slot) -> {
                Account author = request.getProfile();

                if (author == null) return;

                add(slot, Item.of(Material.SKULL_ITEM, 3, getColorByToggle(author.isOnline()) + author.getName(),
                                "",
                                "§7Data de envio: §f" + DateUtil.getSimpleDate(request.getCreatedAt()),
                                "§7Expira em: §f" + TimeUtil.formatTime(request.getExpiresAt(), TimeUtil.TimeFormat.SHORT),
                                "",
                                "§8* §7Botão esquerdo §e" + Constant.ARROW_SYMBOL + " §fAceitar",
                                "§8* §7Botão direito §e" + Constant.ARROW_SYMBOL + " §fRecusar")
                        .skullByBase64(author.getSkin().getValue())
                        .click(event -> {

                            if (event.isLeftClick()) {
                                close();
                                sound(MenuSound.DONE);

                                new AccountCommandProcessMessage(account.getId(), "amigo aceitar " + author.getName(), AccountCommandProcessMessage.CommandServerType.PROXY).submit();
                            } else if (event.isRightClick()) {
                                account.removeFriendRequest(author.getId());

                                sound(MenuSound.ERROR);
                                build();
                            }
                        })
                );
            });

        addBackButtons();

        show();
    }
}
