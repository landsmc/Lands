package net.server.lands.arcade.menu.custom.team;

import net.server.lands.arcade.game.arena.Arena;
import net.server.lands.arcade.structure.team.Team;
import net.server.lands.arcade.user.User;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.util.list.bukkit.ColorUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class TeamSelectorMenu extends Menu {

    private final User user;

    public TeamSelectorMenu(Player player) {
        super(player, "Selecionar time", 4);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build() {
        clear();

        Arena arena = user.getArena();

        List<Team> teams = arena.getTeamList();

        int slot = 10, last = slot;
        for (Team team : teams) {

            boolean isFull = team.isFull(), inTeam = user.getTeam() != null && user.getTeam().equals(team);

            final int finalSlot = slot;
            add(slot, Item.of(Material.WOOL, ColorUtil.getIdByColor(team.getColor()), team.getColoredName(),
                            "",
                            "§7Jogadores: §a" + team.getMembers().size() + "/" + team.getMaxPlayers(),
                            "",
                            inTeam ? "§cSelecionado." : !isFull ? "§eClique para entrar." : "§cCheio.")
                    .updater(view -> {
                        if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                        Item item = getContents().get(finalSlot);

                        if (item != null) {
                            item.lore(
                                    "",
                                    "§7Jogadores: §a" + team.getMembers().size() + "/" + team.getMaxPlayers(),
                                    "",
                                    inTeam ? "§cSelecionado." : !isFull ? "§eClique para entrar." : "§cCheio."
                            );

                            view.setItem(finalSlot, item);

                            getPlayer().updateInventory();
                        }
                    })
                    .click(event -> {

                        if (team.isFull()) {
                            sound(MenuSound.ERROR);

                            getPlayer().sendMessage("§cO time " + team.getColoredName() + "§c está cheio.");
                            return;
                        }

                        if (inTeam) {
                            sound(MenuSound.ERROR);

                            getPlayer().sendMessage("§cVocê já está no time " + team.getColoredName() + "§c.");
                            return;
                        }

                        close();
                        sound(MenuSound.SUCCESS);

                        if (user.getTeam() != null)
                            user.getTeam().getMembers().remove(getPlayer().getUniqueId());

                        team.getMembers().add(getPlayer().getUniqueId());

                        user.setTeam(team);

                        Tag tag = Tag.fromColor(team.getColor().name());

                        user.setTag(tag.getBuilder());

                        user.setState(PlayerState.PLAYING);

                        getPlayer().sendMessage("§aVocê entrou no time " + team.getColoredName() + "§a.");
                    }));

            slot++;
            if (slot == (last + 7)) {
                slot += 2;
                last = slot;
            }
        }

        int specSlot = slot;
        add(specSlot, Item.of(Material.COMPASS, "§aEspectador",
                        "",
                        "§7Jogadores: §a" + (int) arena.getAllUsers().stream().filter(UserModel::isVanish).count(),
                        "",
                        "§eClique para entrar.")
                .updater(view -> {
                    if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                    Item item = getContents().get(specSlot);

                    if (item != null) {
                        item.lore("",
                                "§7Jogadores: §a" + (int) arena.getAllUsers().stream().filter(UserModel::isVanish).count(),
                                "",
                                "§eClique para entrar.");

                        view.setItem(specSlot, item);

                        getPlayer().updateInventory();
                    }
                })
                .click(event -> {

                    close();

                    if (!user.isState(PlayerState.PLAYING)) {
                        sound(MenuSound.ERROR);

                        getPlayer().sendMessage("§cVocê já está no modo espectador.");
                        return;
                    }

                    sound(MenuSound.DONE);

                    if (user.getTeam() != null) {
                        user.getTeam().getMembers().remove(getPlayer().getUniqueId());

                        user.setTeam(null);
                        user.setTag(user.getProfile().getTag());
                    }

                    user.setState(PlayerState.SPECTATOR);

                    getPlayer().sendMessage("§aVocê entrou no modo espectador.");
                }));

        addCloseButton();

        show();
    }
}
