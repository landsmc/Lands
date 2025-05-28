package br.lands.dev.engine.bukkit.menu.account.punishment;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.api.punishment.Punishment;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.revoke.PunishmentRevoke;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.util.list.DateUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class PunishmentMenu extends Menu {

    private final Account account;

    private final PunishmentCategory category;

    public PunishmentMenu(Player player, Account account, PunishmentCategory category, Menu last) {
        super(player, "Histórico de punições", last, 5, 21);

        this.account = account;
        this.category = category;
    }

    @Override
    public void build() {
        clear();

        List<Punishment> punishments;

        if (category == null)
            punishments = account.getPunishments();
        else
            punishments = account.getPunishments(category);

        add(4, Item.of(Material.SKULL_ITEM, 3, "§aInformações",
                "",
                "§7Conta: §f" + account.getName(),
                "§7Fake: §f" + (account.isUsingFake() ? account.getNickname() : "Nenhum"),
                "",
                "§7Primeiro login: §f" + DateUtil.getDate(account.getCreatedAt()),
                "§7Último login: §f" + DateUtil.getDate(account.getLastJoin()),
                "",
                "§7Total de punições: §c" + punishments.size())
                .skullByBase64(account.getSkin().getValue()));

        if (punishments.isEmpty())
            addErrorButton(22, "§cEste jogador não foi punido.");
        else {

            page(punishments, 10, (punishment, slot) -> {

                Item icon = Item.of(Material.PAPER, "§a" + punishment.getCode());

                List<String> lore = new ArrayList<>(List.of(
                        "",
                        "§7Autor: §f" + punishment.getAuthorName(),
                        "",
                        "§7Categoria: §f" + punishment.getCategory().getName(),
                        "§7Razão: §f" + punishment.getReason().getName(),
                        "§8> §7" + punishment.getReasonText(),
                        "",
                        "§7Data de punição: §f" + DateUtil.getDate(punishment.getCreatedAt())
                ));

                if (punishment.isValid()) {
                    lore.addAll(List.of(
                            "§7Expira em: §f" + (punishment.isTemporary() && !punishment.hasExpired() ? DateUtil.getDate(punishment.getExpiresAt()) : "Nunca"),
                            ""
                    ));
                } else {
                    PunishmentRevoke revoke = punishment.getRevoke();

                    lore.addAll(List.of(
                            "",
                            "§7Revogado por: §f" + revoke.getAuthorName(),
                            "§7Data de revogação: §f" + DateUtil.getDate(revoke.getDate()),
                            ""
                    ));
                }

                add(slot, icon.lore(lore));

            });

        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
