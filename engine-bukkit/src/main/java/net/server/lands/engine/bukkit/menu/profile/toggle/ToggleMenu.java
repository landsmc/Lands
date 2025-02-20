package net.server.lands.engine.bukkit.menu.profile.toggle;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Constant;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.item.Item;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.menu.profile.toggle.prefix.TagPrefixMenu;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.toggle.Toggle;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Arrays.asList;

public class ToggleMenu extends Menu {

    private final Profile profile;

    private ToggleType type = ToggleType.DEFAULT;

    public ToggleMenu(Profile profile, Menu last) {
        super(profile.player(), "Preferências", last, 6);

        this.profile = profile;
    }

    @Override
    public void handle() {
        clear();

        List<ToggleType.ToggleItemBuilder> itemList = type.getItemList().render(profile, this);

        if (itemList.isEmpty())
            addErrorButton("§cNão há preferências...");
        else {
            addItem(4, Item.of(Material.HOPPER, "§bFiltrando por:", buildFilterLore())
                    .click(event -> {
                        ToggleType next = type.next(profile);

                        if (next.equals(type)) return;

                        this.type = next;

                        sound(MenuSound.PAGINATED);
                        handle();
                    }));

            itemList.forEach(builder -> builder.apply(this));
        }

        addBackButtons();

        display();
    }

    private List<String> buildFilterLore() {
        return Stream.of(ToggleType.values())
                .filter(t -> (t != ToggleType.VIP || profile.isVip()) && (t != ToggleType.STAFF || profile.isStaffer()))
                .map(t -> (this.type.equals(t) ? "§a" + Constant.ARROW_SYMBOL + " " : "§7") + t.getName())
                .collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
                    list.add(0, "");
                    list.add("");
                    list.add("§eClique para alternar.");
                    return list;
                }));
    }

    @Getter
    @RequiredArgsConstructor
    public enum ToggleType {

        DEFAULT("Padrões", (profile, menu) -> {
            Toggle toggle = profile.getToggle();

            return asList(
                    new ToggleItemBuilder(10, Item.of(Material.PAPER, (toggle.isDirectEnabled() ? "§a" : "§c") + "Mensagens diretas",
                                    "§7Ative ou desative o recebimento",
                                    "§7de mensagens diretas.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isDirectEnabled, toggle::setDirectEnabled, menu, profile)),
                            menu.toggleButton(toggle.isDirectEnabled(), "Mensagens diretas")),

                    new ToggleItemBuilder(12, Item.of(Material.ITEM_FRAME, (toggle.isClanInviteEnabled() ? "§a" : "§c") + "Convites de clã",
                                    "§7Ative ou desative os",
                                    "§7convites de clãs.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isClanInviteEnabled, toggle::setClanInviteEnabled, menu, profile)),
                            menu.toggleButton(toggle.isClanInviteEnabled(), "Convites de clã"))
            );
        }),
        VIP("VIPs", (profile, menu) -> {
            Toggle toggle = profile.getToggle();

            return asList(
                    new ToggleItemBuilder(10, Item.of(Material.PAPER, (toggle.isJoinMessageEnabled() ? "§a" : "§c") + "Mensagem de entrada",
                                    "§7Ative ou desative a notificação",
                                    "§7de entrada no lobby.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isJoinMessageEnabled, toggle::setJoinMessageEnabled, menu, profile)),
                            menu.toggleButton(toggle.isJoinMessageEnabled(), "Mensagem de entrada")),

                    new ToggleItemBuilder(12, Item.of(Material.NAME_TAG, "§aEstilo de tag",
                                    "§7Altere o estilo das tags",
                                    "§7em nossos servidores.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> {
                                menu.sound(MenuSound.PAGINATED);
                                new TagPrefixMenu(profile, menu).handle();
                            }), null)
            );
        }),
        STAFF("Equipe", (profile, menu) -> {
            Toggle toggle = profile.getToggle();

            return new ArrayList<>();
        });

        private final String name;
        private final ToggleItemList itemList;

        public interface ToggleItemList {
            List<ToggleItemBuilder> render(Profile profile, Menu menu);
        }

        public static void handleToggle(Supplier<Boolean> getter, Consumer<Boolean> setter, Menu menu, Profile profile) {
            setter.accept(!getter.get());
            profile.updateToggle(profile.getToggle());

            menu.sound(MenuSound.DONE);
            menu.handle();
        }

        public ToggleType next(Profile profile) {
            if (profile.isStaffer()) return this == STAFF ? DEFAULT : values()[ordinal() + 1];
            if (profile.isVip()) return this == VIP ? DEFAULT : VIP;

            return DEFAULT;
        }

        @Getter
        @AllArgsConstructor
        public static class ToggleItemBuilder {

            private final int slot;

            private final Item item, toggleButton;

            public void apply(Menu menu) {
                int buttonSlot = slot + 9;

                menu.addItem(slot, item);

                if (toggleButton != null)
                    menu.addItem(buttonSlot, toggleButton);
            }
        }
    }
}
