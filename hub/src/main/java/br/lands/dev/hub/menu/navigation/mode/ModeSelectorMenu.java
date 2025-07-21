package br.lands.dev.hub.menu.navigation.mode;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.backend.database.type.redis.message.list.server.ServerSendRequesterMessage;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.cooldown.CooldownType;
import br.lands.dev.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ModeSelectorMenu extends Menu {

    private final User user;

    public ModeSelectorMenu(Player player) {
        super(player, "Selecionar modo", 5);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        Account account = user.getAccount();

        add(4, Item.of(Material.ACACIA_DOOR_ITEM, "§aLobby principal")
                .lore("",
                        "§7Voltar ao lobby principal.")
                .flags(ItemFlag.values())
                .click(event -> {
                    if (account.getServerType().equals(ServerType.HUB)) return;

                    account.redirectTo(ServerType.HUB);
                }));

        buildComponent(20, ServerType.BEDWARS,
                "§7Destrua as camas inimigas,",
                "§7seja o último vivo, e vença!");

        buildComponent(22, ServerType.PRACTICE,
                "§7Jogue modos únicos,",
                "§7e vença os inimigos!");

//        buildComponent(12, ServerType.PVP,
//                "§7Desafie outros jogadores",
//                "§7com suas habilidades especiais.");

        buildComponent(24, ServerType.AQUATIC,
                "§7Enfrente outros jogadores",
                "§7em zonas aquáticas.");

//        add(14, Item.of(Material.DIAMOND_PICKAXE, "§aRankUP Medieval",
//                        "",
//                        "§7Upe o seu Rank",
//                        "§7e torne-se o melhor.",
//                        "",
//                        "§a" + Constant.ARROW_SYMBOL + " Clique para jogar!")
//                .flags(ItemFlag.values())
//                .click(event -> {
//                    close();
//
//                    if (account.hasCooldown(CooldownType.PLAY_GAME)) {
//                        sound(MenuSound.ERROR);
//                        account.send("§cAguarde " + account.getCooldownTime(CooldownType.PLAY_GAME) + " para se conectar novamente.");
//                        return;
//                    }
//
//                    sound(MenuSound.DONE);
//
//                    new ServerSendRequesterMessage(
//                            account.getId(),
//                            "rankup"
//                    ).submit();
//                }));
        add(40, Item.of(Material.BREWING_STAND_ITEM, "§aSala customizada")
                .lore("§7Crie a sua própria sala",
                        "§7para jogar com amigos.",
                        "",
                        "§cEm breve!"
                ));

        show();
    }

    protected void buildComponent(int slot, ServerType server, String... lore) {
        Item item = Item.deserialize(server.getIcon())
                .name("§a" + server.getName())
                .flags(ItemFlag.values());

        Account account = user.getAccount();

        ServerType serverLobby = server.getServerLobby();

        int online = Engine.getServerData().getOnlinePlayers(server) + (serverLobby != null
                ? Engine.getServerData().getOnlinePlayers(serverLobby) : 0);

        List<String> itemLore = new ArrayList<>(Collections.singletonList(""));

        itemLore.addAll(List.of(lore));

        itemLore.addAll(List.of(
                "",
                "§a" + Constant.ARROW_SYMBOL + " Clique para jogar!",
                "§e" + Util.formatNumber(online) + " jogando."
        ));

        // Finalizando configuração de Item
        item.lore(itemLore)
                .updater(view -> {
                    if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                    int onlinePlayers = Engine.getServerData().getOnlinePlayers(server) + (serverLobby != null
                            ? Engine.getServerData().getOnlinePlayers(serverLobby) : 0);

                    itemLore.set(itemLore.size() - 1, "§e" + Util.formatNumber(onlinePlayers) + " jogando.");

                    item.lore(itemLore);

                    view.setItem(slot, item);

                    getPlayer().updateInventory();
                });

        item.click(event -> {
            close();

            if (account.hasCooldown(CooldownType.PLAY_GAME)) {
                sound(MenuSound.ERROR);
                account.send("§cAguarde " + account.getCooldownTime(CooldownType.PLAY_GAME) + " para se conectar novamente.");
                return;
            }

            sound(MenuSound.DONE);

            account.redirectTo(serverLobby != null ? serverLobby : server);
            account.setCooldown(CooldownType.PLAY_GAME, TimeUnit.SECONDS.toMillis(3));
        });

        add(slot, item);
    }

}
