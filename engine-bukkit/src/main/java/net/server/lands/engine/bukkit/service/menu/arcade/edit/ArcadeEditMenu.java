package net.server.lands.engine.bukkit.service.menu.arcade.edit;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.profile.member.objects.arcade.ArcadeMenuData;
import net.server.lands.engine.util.list.serialization.Serialization;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ArcadeEditMenu extends Menu {

    private final ArcadeType arcade;
    private final Member member;

    public ArcadeEditMenu(Player player, ArcadeType arcade, Menu last) {
        super(player, "Editar inventário: " + arcade.getFullName(), last, 6);

        this.arcade = arcade;
        this.member = Engine.getMemberController().of(player.getUniqueId(), arcade.getServer());

        // Executando configuração
        setAllowClick(true);
        setAllowShift(false);
        setAllowDrag(false);

        addProtectedContent(45, 46, 47, 51, 52, 53);
    }

    @Override
    public void build() {
        clear();

        if (member == null)
            addErrorButton("§cNão foi possível carregar a sua conta.");
        else {
            ArcadeMenuData data = member.getArcadeMenu(arcade);

            String base64 = data.getBase64();

            String[] menu = base64.split(" @ ");

            if (menu.length <= 1)
                addErrorButton("§cNão foi possível carregar o inventário.");
            else {
                String inside64 = menu[0], hotbar64 = menu[1];

                // Inserindo itens da hotbar
                List<ItemStack> hotbar = Serialization.itemStackArrayFromBase64(hotbar64);

                int slot = 36;
                for (ItemStack stack : hotbar) {
                    if (slot > 44) return;

                    if (stack == null)
                        stack = new ItemStack(Material.AIR);

                    Item item = Item.of(stack.getType(), stack.getDurability(), stack.getAmount());

                    item.updateMeta(stack.getItemMeta());

                    add(slot, item);
                    slot++;
                }

                // Inserindo itens internos
                List<ItemStack> inside = Serialization.itemStackArrayFromBase64(inside64);

                slot = 0;
                for (ItemStack stack : inside) {
                    if (slot > 26) return;

                    if (stack == null)
                        stack = new ItemStack(Material.AIR);

                    Item item = Item.of(stack.getType(), stack.getDurability(), stack.getAmount());

                    item.updateMeta(stack.getItemMeta());

                    add(slot, item);
                    slot++;
                }

                // Adicionar botões clicáveis: Salvar, Redefinir e Cancelar
                add(getTotalSlots() - 6, Item.of(Material.SKULL_ITEM, 3, "§eRedefinir inventário",
                                "§7Redefina o inventário",
                                "§7para o padrão original.",
                                "",
                                "§aClique para redefinir.")
                        .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2RhMjlmZTIzYjY5Zjc2YmM0OTQ3NDEwMjIyNmIwNjk5Y2EyYTVhZDExZjdhNDg1NDJiMTNhZDljYWJhZjg5ZCJ9fX0=")
                        .click(event -> {
                            String originBase64 = data.getOriginBase64();

                            if (originBase64.equalsIgnoreCase(base64)) {
                                sound(MenuSound.ERROR);

                                getPlayer().sendMessage("§cVocê não fez alterações no seu inventário de " + arcade.getFullName() + ".");
                                return;
                            }

                            data.setBase64(originBase64);

                            member.updateMenu(data);

                            sound(MenuSound.SUCCESS);
                            close();

                            getPlayer().sendMessage("§eVocê redefiniu o seu inventário de §b" + arcade.getFullName() + "§e!");
                        }), true);

                add(getTotalSlots() - 5, Item.of(Material.SKULL_ITEM, 3, "§cCancelar alterações",
                                "§7Cancele todas as alterações",
                                "§7que você fez no inventário.",
                                "",
                                "§eClique para cancelar.")
                        .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzNhMDNjMDZmZmUyMzU2Y2UwMGFlZjViNzA4ODc4ZDJmZTQzNjVhOTdiYzRkYWUxZTE1NDJjMjdiMmViMzBkZCJ9fX0=")
                        .click(event -> {
                            sound(MenuSound.ERROR);

                            if (isReturnable())
                                getLast().build();
                            else
                                close();

                            getPlayer().sendMessage("§cVocê cancelou as alterações do inventário de " + arcade.getFullName() + ".");
                        }), true);

                add(getTotalSlots() - 4, Item.of(Material.SKULL_ITEM, 3, "§aSalvar alterações",
                                "§7Salve todas as alterações",
                                "§7que você fez no inventário.",
                                "",
                                "§eClique para salvar.")
                        .skullByBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjliNDNmODEzZGMxZjhjODUzNDU0YzQ1ZjFlZGU5NGY0Mzg3M2RmNDc0MmNkOTBkMThlYzg0MmZhZmI4ODc4ZCJ9fX0=")
                        .click(event -> {
                            InventoryView view = event.getView();

                            List<ItemStack> itemList = Arrays
                                    .stream(view.getTopInventory().getContents())
                                    .collect(Collectors.toList());

                            List<ItemStack> top = itemList.subList(0, 27),
                                    bottom = itemList.subList(36, 45);

                            String topBase64 = Serialization.itemStackArrayToBase64(top),
                                    bottomBase64 = Serialization.itemStackArrayToBase64(bottom);

                            String menuBase64 = topBase64 + " @ " + bottomBase64;

                            if (menuBase64.equalsIgnoreCase(base64)) {
                                sound(MenuSound.ERROR);

                                getPlayer().sendMessage("§cVocê não fez nenhuma alteração no seu inventário.");
                            } else {
                                close();
                                sound(MenuSound.SUCCESS);

                                data.setBase64(menuBase64);
                                member.updateMenu(data);

                                getPlayer().sendMessage("§aVocê salvou as alterações do inventário de §e" + arcade.getFullName() + "§a.");
                            }
                        }), true);
            }
        }

        // Adicionar fileira de vidro
        for (int i = 0; i < 9; i++)
            add((getRows() - 3) * 9 + i, Item.of(Material.STAINED_GLASS_PANE, 7, " "), true);

        addBackButtons(45);

        show();
    }


}
