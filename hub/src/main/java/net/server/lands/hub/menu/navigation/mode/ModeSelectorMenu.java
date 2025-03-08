package net.server.lands.hub.menu.navigation.mode;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.server.enums.ServerType;
import net.server.lands.engine.util.Util;
import net.server.lands.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ModeSelectorMenu extends Menu {

    private final User user;

    public ModeSelectorMenu(Player player) {
        super(player, "Selecionar modo", 4);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        add(10, Item.of(Material.ACACIA_DOOR_ITEM, "§eLobby Principal",
                        "§7Visite o Lobby Principal",
                        "§7do servidor.",
                        "",
                        "§aClique para ir.")
                .click(event -> {
                    close();
                    sound(MenuSound.SUCCESS);

                    getPlayer().performCommand("lobby");
                }));

        add(19, Item.of(Material.SKULL_ITEM, 3, "§aSeu Manoel",
                        "§7Quando o assunto é vender,",
                        "§7pode contar com o Manoel!",
                        "",
                        "§7Deseja ter §aVIPs§7, §6Medalhas§7 ou §cTags",
                        "§7exclusivas? Visite nosso site em:",
                        "§b" + Constant.SERVER_STORE,
                        "",
                        "§eClique para visitar.")
                .skullByBase64(Constant.MANOEL_SKIN_VALUE)
                .click(event -> {
                    close();
                    sound(MenuSound.SUCCESS);

                    TextComponent message = new TextComponent("§eVisite nosso site em §b" + Constant.SERVER_STORE + "§e, ou clique ");

                    TextComponent click = new TextComponent("§6§lAQUI");
                    click.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, Constant.SERVER_STORE));

                    message.addExtra(click);
                    message.addExtra("§e.");

                    getPlayer().sendMessage(message);
                }));

        buildComponent(12, ServerType.BEDWARS,
                "§7Destrua as camas inimigas,",
                "§7seja o último vivo, e vença!");

        buildComponent(13, ServerType.PRACTICE,
                "§7Jogue modos únicos,",
                "§7e vença os inimigos!");

        buildComponent(14, ServerType.PVP,
                "§7Desafie outros jogadores",
                "§7com suas habilidades especiais.");

        show();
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
                "§a" + Constant.ARROW_SYMBOL + " Clique para entrar!",
                "§e" + Util.formatNumber(online) + " jogadores."
        ));

        // Finalizando configuração de Item
        item.lore(itemLore)
                .updater(view -> {
                    if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                    // Atualizando última e penúltima linha
                    boolean blink = (System.currentTimeMillis() / 1000) % 2 == 0;

                    int onlinePlayers = Engine.getServerData().getOnlinePlayers(server) + (serverLobby != null
                            ? Engine.getServerData().getOnlinePlayers(serverLobby) : 0);

                    itemLore.set(itemLore.size() - 2, "§a" + (blink ? Constant.ARROW_SYMBOL : "") + " Clique para entrar!");
                    itemLore.set(itemLore.size() - 1, "§e" + Util.formatNumber(onlinePlayers) + " jogadores.");

                    item.lore(itemLore);

                    view.setItem(slot, item);

                    getPlayer().updateInventory();
                });

        item.click(event -> {
            close();
            sound(MenuSound.DONE);

            user.getProfile().redirectTo(serverLobby != null ? serverLobby : server);
        });

        add(slot, item);
    }

}
