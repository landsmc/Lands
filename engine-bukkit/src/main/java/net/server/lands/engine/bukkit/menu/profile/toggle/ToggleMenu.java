package net.server.lands.engine.bukkit.menu.profile.toggle;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.server.lands.engine.Constant;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.api.item.Item;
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
    public void build() {
        clear();

        List<ToggleType.ToggleItemBuilder> itemList = type.getItemList().render(profile, this);

        if (itemList.isEmpty())
            addErrorButton(22, "§cNão há preferências.");
        else {
            itemList.forEach(builder -> builder.apply(this));
        }

        add(4, Item.of(Material.HOPPER, "§bFiltrando por:", buildFilterLore())
                .click(event -> {
                    ToggleType next = type.next(profile);

                    if (next.equals(type)) return;

                    this.type = next;

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        addBackButtons();

        show();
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
                    new ToggleItemBuilder(10, Item.of(Material.PAPER, menu.getColorByToggle(toggle.isDirectEnabled()) + "Mensagens diretas",
                                    "§7Ative ou desative o recebimento",
                                    "§7de mensagens diretas.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isDirectEnabled, toggle::setDirectEnabled, menu, profile)),
                            menu.toggleButton(toggle.isDirectEnabled(), "Mensagens diretas")),

                    new ToggleItemBuilder(12, Item.of(Material.ITEM_FRAME, menu.getColorByToggle(toggle.isClanInviteEnabled()) + "Convites de clã",
                                    "§7Ative ou desative os",
                                    "§7convites de clãs.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isClanInviteEnabled, toggle::setClanInviteEnabled, menu, profile)),
                            menu.toggleButton(toggle.isClanInviteEnabled(), "Convites de clã")),

                    new ToggleItemBuilder(14, Item.of(Material.EMPTY_MAP, menu.getColorByToggle(toggle.isClanChatEnabled()) + "Chat do clã",
                                    "§7Ative ou desative",
                                    "§7o chat do seu clã.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isClanChatEnabled, toggle::setClanChatEnabled, menu, profile)),
                            menu.toggleButton(toggle.isClanChatEnabled(), "Chat do clã")),

                    new ToggleItemBuilder(16, Item.of(Material.BED, menu.getColorByToggle(toggle.isConfirmHubEnabled()) + "Confirmar voltar para lobby",
                                    "§7Ative ou desative",
                                    "§7a confirmação para voltar ao lobby.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isConfirmHubEnabled, toggle::setConfirmHubEnabled, menu, profile)),
                            menu.toggleButton(toggle.isConfirmHubEnabled(), "Confirmar voltar para lobby")),

                    new ToggleItemBuilder(28, Item.of(Material.CAKE, menu.getColorByToggle(toggle.isPartyInviteEnabled()) + "Convites de party",
                                    "§7Ative ou desative",
                                    "§7os convites de party.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isPartyInviteEnabled, toggle::setPartyInviteEnabled, menu, profile)),
                            menu.toggleButton(toggle.isPartyInviteEnabled(), "Convites de party")),

                    new ToggleItemBuilder(30, Item.of(Material.COOKIE, menu.getColorByToggle(toggle.isFriendRequestEnabled()) + "Pedidos de amizade",
                                    "§7Ative ou desative",
                                    "§7os pedidos de amizade.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isFriendRequestEnabled, toggle::setFriendRequestEnabled, menu, profile)),
                            menu.toggleButton(toggle.isFriendRequestEnabled(), "Pedidos de amizade")),

                    new ToggleItemBuilder(32, Item.of(Material.EXP_BOTTLE, menu.getColorByToggle(toggle.isViewStatsEnabled()) + "Ver estatísticas",
                                    "§7Permita que outros jogadores",
                                    "§7vejam suas estatísticas.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isViewStatsEnabled, toggle::setViewStatsEnabled, menu, profile)),
                            menu.toggleButton(toggle.isViewStatsEnabled(), "Ver estatísticas"))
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
                                new TagPrefixMenu(profile, menu).build();
                            }), null)
            );
        }),
        STAFF("Equipe", (profile, menu) -> {
            Toggle toggle = profile.getToggle();

            return asList(

                    new ToggleItemBuilder(10, Item.of(Material.EMPTY_MAP, menu.getColorByToggle(toggle.isCommandLogsEnabled()) + "Logs de comandos",
                                    "§7Ative ou desative",
                                    "§7as logs de comandos.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isCommandLogsEnabled, toggle::setCommandLogsEnabled, menu, profile)),
                            menu.toggleButton(toggle.isCommandLogsEnabled(), "Logs de comandos")),

                    new ToggleItemBuilder(12, Item.of(Material.BOOK, menu.getColorByToggle(toggle.isReportNotifyEnabled()) + "Notificação de denúncia",
                                    "§7Ative ou desative",
                                    "§7as notificações de denúncias.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isReportNotifyEnabled, toggle::setReportNotifyEnabled, menu, profile)),
                            menu.toggleButton(toggle.isReportNotifyEnabled(), "Notificação de denúncia")),

                    new ToggleItemBuilder(14, Item.of(Material.HOPPER, menu.getColorByToggle(toggle.isAutoVanishEnabled()) + "Vanish automático",
                                    "§7Ative ou desative",
                                    "§7o vanish automático.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isAutoVanishEnabled, toggle::setAutoVanishEnabled, menu, profile)),
                            menu.toggleButton(toggle.isAutoVanishEnabled(), "Vanish automático")),

                    new ToggleItemBuilder(16, Item.of(Material.PAPER, menu.getColorByToggle(toggle.isStaffChatMessagesEnabled()) + "Mensagens da equipe",
                                    "§7Ative ou desative",
                                    "§7as mensagens do chat da equipe.",
                                    "",
                                    "§eClique para alternar.")
                            .click(event -> handleToggle(toggle::isStaffChatMessagesEnabled, toggle::setStaffChatMessagesEnabled, menu, profile)),
                            menu.toggleButton(toggle.isStaffChatMessagesEnabled(), "Mensagens da equipe"))
            );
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
            menu.build();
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

                menu.add(slot, item);

                if (toggleButton != null)
                    menu.add(buttonSlot, toggleButton);
            }
        }
    }
}
