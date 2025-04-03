package net.server.lands.engine.bukkit.service.menu.profile.friend;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.service.menu.profile.friend.objects.FriendPendingMenu;
import net.server.lands.engine.bukkit.service.menu.profile.friend.objects.FriendReceivedMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.friend.Friend;
import net.server.lands.engine.util.list.DateUtil;
import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class FriendMenu extends Menu {

    private final Profile profile;

    public FriendMenu(Player player, Menu last) {
        super(player, "Amigos", last, 6, 21);

        this.profile = Engine.getProfileController().of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        List<Friend> friendList = profile.getFriends();

        if (friendList.isEmpty())
            addErrorButton(22, "§cNão há amigos.");
        else
            page(friendList, 10, (friend, slot) -> {
                Profile friendProfile = friend.getProfile();

                add(slot, Item.of(Material.SKULL_ITEM, 3, getColorByToggle(friendProfile.isOnline()) + friendProfile.getName(),
                                "",
                                "§7Apelido: " + (friendProfile.isUsingFake() ? friendProfile.getNickname() : "Nenhum"),
                                "§7Data de início: §f" + DateUtil.getSimpleDate(friend.getCreatedAt().toEpochMilli()),
                                "",
                                "§cBotão direito para desfazer amizade."
                        ).skullByBase64(friendProfile.getSkin().getValue())
                        .click(event -> {

                            if (event.isRightClick()) {
                                close();
                                sound(MenuSound.DONE);

                                new ProfileCommandProcessMessage(profile.getId(), "amigo remover " + friendProfile.getName(), ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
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
                    new FriendPendingMenu(profile, this).build();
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

                                Profile target = Engine.getProfileData().of(snapshot.getText());

                                if (target == null) {
                                    sound(MenuSound.ERROR);
                                    player.sendMessage("§cO jogador '" + snapshot.getText() + "' não foi encontrado.");

                                    return Collections.singletonList(AnvilGUI.ResponseAction.replaceInputText("Insira o jogador..."));
                                }

                                if (profile.isFriend(target.getId())) {
                                    sound(MenuSound.ERROR);
                                    player.sendMessage("§cO jogador '" + target.getName() + "' já é seu amigo.");

                                    build();

                                    return Collections.emptyList();
                                }

                                close();
                                sound(MenuSound.DONE);

                                new ProfileCommandProcessMessage(
                                        player.getUniqueId(),
                                        "amigo adicionar " + target.getName(),
                                        ProfileCommandProcessMessage.CommandServerType.PROXY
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
                    new FriendReceivedMenu(profile, this).build();
                }));

        addBackButtons();

        show();
    }
}
