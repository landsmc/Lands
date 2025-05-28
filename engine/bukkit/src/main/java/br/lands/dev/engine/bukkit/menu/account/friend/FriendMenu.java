package br.lands.dev.engine.bukkit.menu.account.friend;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.backend.database.type.redis.message.list.account.command.AccountCommandProcessMessage;
import br.lands.dev.engine.bukkit.BukkitEngine;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.menu.account.friend.objects.FriendPendingMenu;
import br.lands.dev.engine.bukkit.menu.account.friend.objects.FriendReceivedMenu;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.account.metadata.friend.Friend;
import br.lands.dev.engine.util.list.DateUtil;
import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class FriendMenu extends Menu {

    private final Account account;

    public FriendMenu(Player player, Menu last) {
        super(player, "Amigos", last, 6, 21);

        this.account = Engine.getAccountController().of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        List<Friend> friendList = account.getFriends();

        if (friendList.isEmpty())
            addErrorButton(22, "§cNão há amigos.");
        else
            page(friendList, 10, (friend, slot) -> {
                Account friendAccount = friend.getProfile();

                add(slot, Item.of(Material.SKULL_ITEM, 3, getColorByToggle(friendAccount.isOnline()) + friendAccount.getName(),
                                "",
                                "§7Apelido: " + (friendAccount.isUsingFake() ? friendAccount.getNickname() : "Nenhum"),
                                "§7Data de início: §f" + DateUtil.getSimpleDate(friend.getCreatedAt()),
                                "",
                                "§cBotão direito para desfazer amizade."
                        ).skullByBase64(friendAccount.getSkin().getValue())
                        .click(event -> {

                            if (event.isRightClick()) {
                                close();
                                sound(MenuSound.DONE);

                                new AccountCommandProcessMessage(account.getId(), "amigo remover " + friendAccount.getName(), AccountCommandProcessMessage.CommandServerType.PROXY).submit();
                            }
                        }));
            });

        add(5, 3, Item.of(Material.EMPTY_MAP, "§aPedidos enviados",
                        "§7Veja os pedidos de amizade",
                        "§7que você enviou.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new FriendPendingMenu(account, this).build();
                }));

        add(5, 5, Item.of(Material.NAME_TAG, "§aAdicionar amigo(a)",
                        "§eClique para adicionar.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);

                    // Criar inventário de Anvil
                    new AnvilGUI.Builder()
                            .onClose(snapshot -> close())
                            .itemLeft(Item.of(Material.NAME_TAG, "§fInsira o jogador..."))
                            .itemOutput(Item.of(Material.NAME_TAG, "§fInsira o jogador..."))
                            .onClick((slot, snapshot) -> {
                                if (slot != AnvilGUI.Slot.OUTPUT)
                                    return Collections.emptyList();

                                Player player = snapshot.getPlayer();

                                Account target = Engine.getAccountData().of(snapshot.getText());

                                if (target == null) {
                                    sound(MenuSound.ERROR);
                                    player.sendMessage("§cO jogador '" + snapshot.getText() + "' não foi encontrado.");

                                    return Collections.singletonList(AnvilGUI.ResponseAction.replaceInputText("Insira o jogador..."));
                                }

                                if (account.isFriend(target.getId())) {
                                    sound(MenuSound.ERROR);
                                    player.sendMessage("§cO jogador '" + target.getName() + "' já é seu amigo.");

                                    build();

                                    return Collections.emptyList();
                                }

                                close();
                                sound(MenuSound.DONE);

                                new AccountCommandProcessMessage(
                                        player.getUniqueId(),
                                        "amigo adicionar " + target.getName(),
                                        AccountCommandProcessMessage.CommandServerType.PROXY
                                ).submit();

                                return Collections.emptyList();
                            })
                            .text("Insira o jogador...")
                            .plugin(BukkitEngine.getInstance())
                            .open(getPlayer());
                }));

        add(5, 7, Item.of(Material.BOOK, "§aPedidos recebidos",
                        "§7Veja os pedidos de amizade",
                        "§7que você recebeu.",
                        "",
                        "§eClique para ver.")
                .click(event -> {
                    sound(MenuSound.PAGINATED);
                    new FriendReceivedMenu(account, this).build();
                }));

        addBackButtons();

        show();
    }
}
