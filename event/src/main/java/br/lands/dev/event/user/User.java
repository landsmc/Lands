package br.lands.dev.event.user;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.util.list.bukkit.BukkitUtil;
import br.lands.dev.event.game.state.GameState;
import br.lands.dev.event.game.team.Team;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.bukkit.api.sidebar.Sidebar;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.event.Event;
import br.lands.dev.event.game.Game;
import br.lands.dev.event.game.variable.Variable;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class User extends UserModel
{

    private int kills = 0;

    public User(UUID id, PlayerState state)
    {
        super(id, state);
    }

    @Override
    public void handle()
    {
        Player player = getPlayer();

        if (player != null) {
            setSidebar(new Sidebar(getPlayer(), Variable.GAME_NAME.getValueAs(String.class)));

            Game game = Event.getGame();

            if (getState().equals(PlayerState.PLAYING))
                game.send(getAccount().getColoredName() + " §eentrou! (§b" + game.getOnlineCount() + "§e/§b" + game.getMaxPlayers() + "§e)");

            game.handleSidebar(this);
            game.handleHotbar(player);
        }
    }

    @Override
    public void setState(PlayerState state)
    {
        super.setState(state);

        Player player = getPlayer();

        switch (state) {
            case PLAYING -> player.setFlying(false);
            case VANISH, SPECTATOR -> {
                player.setAllowFlight(true);
                player.setFlying(true);
                player.setHealth(player.getMaxHealth());
            }
        }

        Game game = Event.getGame();

        if (game != null && game.isState(GameState.PLAYING)) {

            game.handleSidebar(this);

            if (!game.isDie() && game.getDieSpawnPoint() != null) {
                player.teleport(game.getDieSpawnPoint());
            }
        }
    }

    @Override
    public boolean isSpectator()
    {
        return isState(PlayerState.SPECTATOR) || isState(PlayerState.VANISH);
    }

    public void loadTeam()
    {
        Team team = getEventTeam();

        if (team != null) {
            Player player = getPlayer();

            BukkitUtil.sendLeatherArmor(player, team.getRgb());

            Account account = getAccount();

            setTag(team.getTag());

            TagHandler.updateTag(account, team.getTag());
        }
    }

    public Team getEventTeam()
    {
        Game game = Event.getGame();

        if (!game.isTeam()) return null;

        return game.getTeams().stream()
                .filter(team -> team.getMembers().contains(getAccount().getId()))
                .findFirst()
                .orElse(null);
    }

    public boolean inTeam(Team team)
    {
        Team your = getEventTeam();

        return your != null && your.getName().equalsIgnoreCase(team.getName());
    }
}
