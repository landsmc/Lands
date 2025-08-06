package br.lands.dev.engine.bukkit.menu.arcade.type.bedwars.quick.share;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.member.type.bedwars.BedMember;
import br.lands.dev.engine.member.type.bedwars.objects.menu.item.BedItem;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.share.FavoriteItemShare;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class ShareSearchMenu extends Menu {

    private final List<Account> sharedAccounts;
    private final List<BedItem> favoriteItems;

    public ShareSearchMenu(Player player, List<BedItem> favoriteItems, Menu last) {
        super(player, "Compartilhar favoritos", last, 6, 21);

        Account sender = Engine.getAccountData().of(player.getUniqueId());

        this.sharedAccounts = Engine.getAccountController()
                .list(account -> {
                    if (account == null || account.getId().equals(player.getUniqueId())) return false;

                    BedMember member = (BedMember) Engine.getMemberController().of(account.getId(), ServerType.BEDWARS);

                    if (member == null) return false;

                    FavoriteItemShare share = FavoriteItemShare.of(player.getUniqueId(), account.getId());

                    if (share != null) return false;

                    /* Verificando estado de compartilhamento */
                    if (sender != null && !member.checkShare(sender)) return false;

                    Player target = account.player();

                    return target != null && target.getWorld().equals(player.getWorld());
                });

        this.favoriteItems = favoriteItems;
    }

    @Override
    public void build() {
        clear();

        if (sharedAccounts.isEmpty())
            addErrorButton("§cNão há jogadores para compartilhar...");
        else {

            page(sharedAccounts, 10, (account, slot) -> {

                add(slot, Item.of(Material.SKULL_ITEM, 3, "§a" + account.getNickname(),
                                "§eClique para compartilhar",
                                "§eseus favoritos.")
                        .skullByBase64(account.getSkin().getValue())
                        .click(event -> {
                            close();
                            sound(MenuSound.DONE);

                            new FavoriteItemShare(getPlayer().getUniqueId(), account.getId(), favoriteItems);

                            getPlayer().sendMessage("§eOs favoritos foram compartilhados com §6" + account.getNickname() + "§e!");

                            TextComponent message = new TextComponent("\n§6" + getPlayer().getName() + "§e compartilhou os favoritos com você.");

                            TextComponent open = new TextComponent("§a§lCLIQUE AQUI");

                            open.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/share " + getPlayer().getUniqueId()));

                            message.addExtra("\n");
                            message.addExtra(open);
                            message.addExtra("§e para visualizar.");
                            message.addExtra("\n");

                            account.send(message);
                        }));
            });
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
