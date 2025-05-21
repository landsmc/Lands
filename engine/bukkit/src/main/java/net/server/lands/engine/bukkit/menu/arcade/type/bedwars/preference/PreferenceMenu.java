package net.server.lands.engine.bukkit.menu.arcade.type.bedwars.preference;

import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.Constant;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.BukkitEngine;
import net.server.lands.engine.bukkit.api.hologram.type.client.HologramClient;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.api.sidebar.Sidebar;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.member.type.bedwars.BedMember;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.BedMetadata;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.profile.ProfileType;
import net.server.lands.engine.util.Util;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

public class PreferenceMenu extends Menu {

    private final BedMember member;

    public PreferenceMenu(Player player, BedMember member, Menu last) {
        super(player, "Preferências", last, 5);

        this.member = member;
    }

    @Override
    public void build() {
        clear();

        BedMetadata metadata = member.getMetadata();

        /* Temporizador da TNT */
        add(10, Item.of(Material.TNT, getColorByToggle(metadata.isTntTimerEnabled()) + "Temporizador da TNT",
                        "§7Clique para " + (metadata.isTntTimerEnabled() ? "desativar" : "ativar"),
                        "§7o temporizador da TNT.",
                        "",
                        "§7Estado: " + (metadata.isTntTimerEnabled() ? "§aAtivo" : "§cInativo"),
                        "",
                        "§eClique para alternar!")
                .click(event -> {
                    metadata.setTntTimerEnabled(!metadata.isTntTimerEnabled());
                    member.saveMetadata(metadata);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        add(19, toggleButton(metadata.isTntTimerEnabled(), "Temporizador da TNT")
                .click(event -> {
                    metadata.setTntTimerEnabled(!metadata.isTntTimerEnabled());
                    member.saveMetadata(metadata);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        /* Tipo de Perfíl */
        ProfileType profile = metadata.getProfile();

        add(12, Item.of(profile.equals(ProfileType.RANKED) ? Material.IRON_SWORD : Material.BOW, "§aEstilo de perfíl",
                        "§7Altere o estilo do",
                        "§7seu perfíl para outros jogadores.",
                        "",
                        "§7Usando: §a" + profile.getName(),
                        "",
                        "§eClique para alternar!")
                .flags(ItemFlag.values())
                .click(event -> {
                    ProfileType next = profile.equals(ProfileType.RANKED) ? ProfileType.NORMAL : ProfileType.RANKED;

                    member.setProfile(next);
                    handleSidebarProfileUpdate(member, next);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        add(21, Item.of(Material.INK_SACK, profile.equals(ProfileType.NORMAL) ? 11 : 1, "§aEstilo de perfíl",
                        "§7Altere o estilo do",
                        "§7seu perfíl para outros jogadores.",
                        "",
                        "§7Usando: §a" + profile.getName(),
                        "",
                        "§eClique para alternar!")
                .click(event -> {
                    ProfileType next = profile.equals(ProfileType.RANKED) ? ProfileType.NORMAL : ProfileType.RANKED;

                    member.setProfile(next);
                    handleSidebarProfileUpdate(member, next);

                    sound(MenuSound.PAGINATED);
                    build();
                }));

        if (isReturnable())
            addBackButton();

        show();
    }

    protected void handleSidebarProfileUpdate(BedMember member, ProfileType next) {
        UserModel user = UserModel.of(member.getId());

        if (user != null) {
            Player player = user.getProfile().player();

            if (player != null) {
                Sidebar sidebar = user.getSidebar();

                int xp = member.isProfile(ProfileType.NORMAL)
                        ? member.getInfoLevelXp()
                        : member.getEloXp(),
                        minXp = member.isProfile(ProfileType.NORMAL)
                                ? member.getMinXpLevel()
                                : member.getNextElo() != null ? member.getNextElo().getMinXp() : member.getElo().getMinXp();

                if (sidebar != null) {
                    sidebar.updateRow("rank", member.isProfile(ProfileType.RANKED) ? "Rank: " + member.getElo().getFullName()
                            : "Nível: " + member.getLevelId());

                    sidebar.updateRow("progress", "Progresso: §b" + Util.formatNumberWithLetter(xp) + "§7/§a" + Util.formatNumberWithLetter(minXp));
                    sidebar.updateRow("progress_bar", " §8[" + Util.createProgressBar(
                            ChatColor.GREEN, ChatColor.GRAY, Constant.SQUARE_SYMBOL, xp, minXp, 10, false) + "§8]");
                }

                // Atualizar holograma
                HologramClient detail = BukkitEngine.getManager().getHologram().getClient(player, "stats-details");

                if (detail != null) {
                    detail.setText(0, member.isProfile(ProfileType.NORMAL)
                            ? "Seu nível: " + member.getLevelId()
                            : "Seu rank: " + member.getElo().getFullName());

                    detail.setText(1, "§f["
                            + Util.createProgressBar(ChatColor.GREEN, ChatColor.DARK_GRAY, Constant.SQUARE_SYMBOL, xp, minXp, 10) + "§f] "
                            + "§7(" + Util.formatNumberWithLetter(xp) + "/" + Util.formatNumberWithLetter(minXp) + ")");
                }
            }
        }
    }
}
