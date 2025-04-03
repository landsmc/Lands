package net.server.lands.engine.bukkit.service.menu.profile.friend.objects;

import net.server.lands.engine.Constant;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.friend.info.request.FriendRequest;
import net.server.lands.engine.util.list.DateUtil;
import net.server.lands.engine.util.list.TimeUtil;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public class FriendReceivedMenu extends Menu {

    private final Profile profile;

    public FriendReceivedMenu(Profile profile, Menu last) {
        super(profile.player(), "Pedidos recebidos", last, 5, 14);

        this.profile = profile;
    }

    @Override
    public void build() {
        clear();

        List<FriendRequest> requests = new ArrayList<>(profile.getFriendRequests());

        if (requests.isEmpty())
            addErrorButton(22, "§cNão há pedidos recebidos.");
        else
            page(requests, 10, (request, slot) -> {
                Profile author = request.getProfile();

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

                                new ProfileCommandProcessMessage(profile.getId(), "amigo aceitar " + author.getName(), ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
                            } else if (event.isRightClick()) {
                                profile.removeFriendRequest(author.getId());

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
