package br.lands.dev.hub.architect.type.practice.menu;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.enums.Slot;
import br.lands.dev.engine.api.arcade.objects.type.ArcadeType;
import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.bukkit.menu.arcade.edit.ArcadeEditSelectorMenu;
import br.lands.dev.engine.server.enums.ServerType;
import br.lands.dev.engine.util.Util;
import br.lands.dev.hub.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PracticeModeMenu extends Menu {

    private final User target;

    private Slot slot = Slot.SOLO;

    public PracticeModeMenu(Player player, User target) {
        super(player, "Selecionar modo", 6, 14);

        this.target = target;
    }

    @Override
    public void build() {
        clear();

        User user = (User) User.of(getPlayer().getUniqueId());

        List<ArcadeType> arcadeList = ArcadeType.fromServer(ServerType.PRACTICE, false)
                .stream()
                .filter(arcade -> arcade.getSlot().equals(slot))
                .sorted(Comparator.comparing(ArcadeType::getName))
                .toList();

        if (arcadeList.isEmpty())
            addErrorButton("§cNão há modos...");
        else {
            int column;
            for (column = 1; column < 10; column++) {
                add(2, column, Item.of(Material.STAINED_GLASS_PANE, 7, "§7"));
            }

            Slot[] slots = new Slot[]{Slot.SOLO, Slot.DUO};

            column = 2;
            for (Slot slot : slots) {

                add(1, column, buildSlot(slot, slot.getIcon()));

                if (this.slot.equals(slot))
                    add(2, column, Item.of(Material.STAINED_GLASS_PANE, 5, "§a"));

                column++;
            }

            add(1, 4, Item.of(Material.NAME_TAG, "§aEventos"));

            add(1, 6, buildRandomMatch(user, arcadeList));

            add(getTotalSlots() - 5, Item.of(Material.ANVIL, "§aEditar inventários",
                            "§7Deseja editar o seu",
                            "§7inventário?",
                            "",
                            "§eClique para editar.")
                    .click(event -> {
                        sound(MenuSound.PAGINATED);
                        new ArcadeEditSelectorMenu(getPlayer(), ServerType.PRACTICE).build();
                    }));

            // Adicionando modos de jogo
            page(arcadeList, 19, (arcade, slot) -> add(slot, buildArcadeItem(user, arcade, slot)));
        }

        show();
    }

    private Item buildSlot(Slot slot, Material icon) {
        return Item.of(icon, "§a" + slot.getName(),
                        (this.slot.equals(slot) ? "§cSelecionado." : "§eClique para selecionar."))
                .amount(slot.ordinal())
                .flags(ItemFlag.values())
                .click(event -> {

                    if (this.slot.equals(slot)) {
                        sound(MenuSound.ERROR);
                        return;
                    }

                    this.slot = slot;

                    sound(MenuSound.PAGINATED);
                    build();
                });
    }

    private Item buildRandomMatch(User user, List<ArcadeType> arcadeList) {
        return Item.of(Material.SKULL_ITEM, 3, "§aPartida aleatória",
                        "§7Não se decidiu?",
                        "§7Busque uma partida aleatória.",
                        "",
                        "§eClique para ir.")
                .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjRkN2NjNGRjYTk4NmE1M2YxZDZiNTJhYWYzNzZkYzZhY2M3M2I4YjI4N2Y0MmRjOGZlZjU4MDhiYjVkNzYifX19")
                .click(event -> {

                    Account account = user.getAccount();

                    ArcadeType arcade = arcadeList.stream()
                            .filter(a -> Engine.getArcadeData().fromType(a) != null)
                            .findAny()
                            .orElse(null);

                    if (arcade == null) {
                        sound(MenuSound.ERROR);
                        account.send("§cNão foi possível encontrar uma partida aleatória.");
                        return;
                    }

                    close();
                    sound(MenuSound.DONE);

                    // Se tiver duelo, enviar convite
                    if (target != null) {
                        Player player = target.getPlayer();

                        if (player == null) {
                            account.send(Constant.TARGET_NOT_FOUND);
                            return;
                        }

                        getPlayer().performCommand(String.format("duel %s %s",
                                player.getName(),
                                arcade.name().toLowerCase()));
                    } else
                        account.redirectTo(arcade);
                });
    }

    private Item buildArcadeItem(User user, ArcadeType arcade, int slot) {
        int onlinePlayers = Engine.getArcadeData().getCurrentPlayers(arcade);

        List<String> lore = new ArrayList<>(arcade.getLore());

        lore.add("");
        lore.add("§e" + Util.formatNumber(onlinePlayers) + " jogando.");

        return Item.of(arcade.getIcon(), "§a" + arcade.getName(), lore)
                .amount(onlinePlayers)
                .click(event -> {
                    close();
                    sound(MenuSound.SUCCESS);

                    Account account = user.getAccount();

                    // Se tiver duelo, enviar convite
                    if (target != null) {
                        Player player = target.getPlayer();

                        if (player == null) {
                            account.send(Constant.TARGET_NOT_FOUND);
                            return;
                        }

                        getPlayer().performCommand(String.format("duel %s %s",
                                player.getName(),
                                arcade.name().toLowerCase()));
                    } else {
                        account.redirectTo(arcade);
                    }
                })
                .updater(view -> {
                    Item content = getContents().get(slot);

                    if (content != null) {
                        List<String> contentLore = content.getItemMeta().getLore();

                        if (contentLore != null && !contentLore.isEmpty()) {
                            int online = Engine.getArcadeData().getCurrentPlayers(arcade);

                            content.setAmount(online);
                            contentLore.set(contentLore.size() - 1, "§e" + Util.formatNumber(online) + " jogando.");

                            view.setItem(slot, content);
                            getPlayer().updateInventory();
                        }
                    }
                });
    }
}
