package net.server.lands.hub.menu;

import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.user.User;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class NavigationMenu extends Menu {

    private final User user;
    private final NavigationType type;

    public NavigationMenu(Player player, NavigationType type) {
        super(player, type.equals(NavigationType.SERVER) ? "Navegação" : "Selecionar Sala", 4, 8);

        this.user = (User) User.of(getPlayer().getUniqueId());
        this.type = type;

        setShowTitlePage(false);
    }

    @Override
    public void handle() {
        clear();

        switch (type) {
            case SERVER: {
                buildComponent(10, ServerType.BEDWARS,
                        "§7Destrua as camas inimigas,",
                        "§7seja o último vivo, e vença!");

                buildComponent(11, ServerType.PRACTICE,
                        "§7Jogue modos únicos,",
                        "§7e vença os inimigos!");

                buildComponent(12, ServerType.PVP,
                        "§7Enfrente outros jogadores",
                        "§7com habilidades especiais.");

                buildComponent(13, ServerType.AQUATIC,
                        "§7Enfrente outros jogadores",
                        "§7em zonas aquáticas.");
                break;
            }

            case ROOM: {
                addItem(10, Item.of(Material.WOOL, 14, "§cLobby #1",
                                "§7Jogadores: §a" + Bukkit.getOnlinePlayers().size() + "/" + Bukkit.getMaxPlayers(),
                                "",
                                "§cVocê está aqui.")
                        .click(event -> {
                            close();
                            sound(MenuSound.ERROR);
                        }));
                break;
            }
        }

        display();
    }

    protected void buildComponent(int slot, ServerType server, String... lore) {
        Item item = Item.of(Material.getMaterial(server.getIcon()), "§a" + server.getName())
                .flags(ItemFlag.values());

        ServerType serverLobby = server.getServerLobby();

        int online = Engine.getServerData().getOnlinePlayers(server) + (serverLobby != null
                ? Engine.getServerData().getOnlinePlayers(serverLobby) : 0);

        List<String> itemLore = new ArrayList<>(Collections.singletonList(""));

        itemLore.addAll(Arrays.asList(lore));

        itemLore.addAll(Arrays.asList(
                "",
                "§a" + Constant.ARROW_SYMBOL + " Clique para jogar!",
                "§7" + Util.formatNumber(online) + " jogando."
        ));

        // Finalizando configuração de Item
        item.lore(itemLore)
                .updater(view -> {
                    if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                    // Atualizando última e penúltima linha
                    boolean blink = (System.currentTimeMillis() / 1000) % 2 == 0;

                    int onlinePlayers = Engine.getServerData().getOnlinePlayers(server) + (serverLobby != null
                            ? Engine.getServerData().getOnlinePlayers(serverLobby) : 0);

                    itemLore.set(itemLore.size() - 2, "§a" + (blink ? Constant.ARROW_SYMBOL : "") + " Clique para jogar!");
                    itemLore.set(itemLore.size() - 1, "§7" + Util.formatNumber(onlinePlayers) + " jogando.");

                    item.lore(itemLore);

                    view.setItem(slot, item);

                    getPlayer().updateInventory();
                });

        item.click(event -> {
            close();
            sound(MenuSound.DONE);

//            user.getAccount().redirect(serverLobby != null ? serverLobby : server);
        });

        addItem(slot, item);
    }

    public enum NavigationType {
        SERVER, ROOM
    }
}