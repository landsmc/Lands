package net.server.lands.hub.menu.navigation.mode;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.store.payment.objects.category.PaymentCategory;
import net.server.lands.engine.backend.database.type.redis.message.list.profile.command.ProfileCommandProcessMessage;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.store.StoreMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.engine.util.list.cooldown.CooldownType;
import net.server.lands.hub.user.User;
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
        super(player, "Selecionar modo", 3);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

//        add(10, Item.of(Material.ACACIA_DOOR_ITEM, "§eLobby Principal",
//                        "§7Visite o Lobby Principal",
//                        "§7do servidor.",
//                        "",
//                        "§aClique para ir.")
//                .click(event -> {
//                    close();
//                    sound(MenuSound.SUCCESS);
//
//                    new ProfileCommandProcessMessage(getPlayer().getUniqueId(), "lobby", ProfileCommandProcessMessage.CommandServerType.PROXY).submit();
//                }));
//
//        add(19, Item.of(Material.SKULL_ITEM, 3, "§aSeu Manoel",
//                        "§7Quando o assunto é vender,",
//                        "§7pode contar com o Manoel!",
//                        "",
//                        "§7Deseja ter §aVIPs§7, §6Medalhas§7 ou §cTags",
//                        "§7exclusivas? Visite nosso site em:",
//                        "§b" + Constant.SERVER_STORE,
//                        "",
//                        "§eClique para ver a loja.")
//                .skullByBase64(Constant.MANOEL_SKIN_VALUE)
//                .click(event -> {
//                    sound(MenuSound.PAGINATED);
//                    new StoreMenu(getPlayer(), PaymentCategory.normal()).build();
//                }));

        buildComponent(10, ServerType.BEDWARS,
                "§7Destrua as camas inimigas,",
                "§7seja o último vivo, e vença!");

        buildComponent(11, ServerType.PRACTICE,
                "§7Jogue modos únicos,",
                "§7e vença os inimigos!");

        buildComponent(12, ServerType.PVP,
                "§7Desafie outros jogadores",
                "§7com suas habilidades especiais.");

        buildComponent(13, ServerType.AQUATIC,
                "§7Enfrente outros jogadores",
                "§7em zonas aquáticas.");

        add(14, Item.of(Material.DIAMOND_PICKAXE, "§aRankUP Medieval",
                        "",
                        "§7Upe o seu Rank",
                        "§7e torne-se o melhor.",
                        "",
                        "§cEm breve.")
                .click(event -> sound(MenuSound.ERROR)));

        show();
    }

    protected void buildComponent(int slot, ServerType server, String... lore) {
        Item item = Item.of(Material.getMaterial(server.getIcon()), "§a" + server.getName())
                .flags(ItemFlag.values());

        Profile profile = user.getProfile();

        ServerType serverLobby = server.getServerLobby();

        int online = Engine.getServerData().getOnlinePlayers(server) + (serverLobby != null
                ? Engine.getServerData().getOnlinePlayers(serverLobby) : 0);

        List<String> itemLore = new ArrayList<>(Collections.singletonList(""));

        itemLore.addAll(Arrays.asList(lore));

        itemLore.addAll(Arrays.asList(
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

            if (profile.hasCooldown(CooldownType.PLAY_GAME)) {
                sound(MenuSound.ERROR);
                profile.send("§cAguarde " + profile.getCooldownTime(CooldownType.PLAY_GAME) + " para se conectar novamente.");
                return;
            }

            sound(MenuSound.DONE);

            profile.redirectTo(serverLobby != null ? serverLobby : server);
            profile.setCooldown(CooldownType.PLAY_GAME, TimeUnit.SECONDS.toMillis(3));
        });

        add(slot, item);
    }

}
