package br.lands.dev.event.game.team.menu;

import br.lands.dev.engine.api.item.Item;
import br.lands.dev.engine.bukkit.api.menu.Menu;
import br.lands.dev.engine.bukkit.api.menu.sound.MenuSound;
import br.lands.dev.engine.util.Util;
import br.lands.dev.engine.util.list.bukkit.ColorUtil;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.game.team.Team;
import br.lands.dev.event.user.User;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class TeamSelectorMenu extends Menu
{

    private final User user;

    public TeamSelectorMenu(Player player)
    {
        super(player, "Selecionar time", 1, 9);

        this.user = (User) User.of(player.getUniqueId());
    }

    @Override
    public void build()
    {

        clear();

        Game game = Event.getGame();

        if (!game.isTeamSelect()) {
            addErrorButton("§cA seleção de times não foi ativada.");
        } else {

            List<Team> teams = game.getTeams().stream().filter(Team::isUnlocked).toList();

            if (teams.isEmpty())
                addErrorButton("§cNenhum time foi desbloqueado até o momento.");
            else
                page(teams, 0, (team, slot) ->
                {

                    final boolean inside = user.inTeam(team);

                    add(slot, Item.of(Material.WOOL, ColorUtil.getIdByColor(team.getColor()), team.getColor() + "Time " + team.getName(),
                                    "§fJogadores: §7" + Util.formatNumber(team.getMembers().size()),
                                    "",
                                    inside ? "§cTime atual." : "§aClique para entrar.")
                            .click(event ->
                            {

                                if (inside) {
                                    sound(MenuSound.ERROR);
                                    return;
                                }

                                close();
                                sound(MenuSound.SUCCESS);

                                team.getMembers().add(getPlayer().getUniqueId());

                                getPlayer().sendMessage("§eVocê entrou no time " + team.getColoredName() + "§e!");

                            }));

                });

        }

        show();
    }
}
