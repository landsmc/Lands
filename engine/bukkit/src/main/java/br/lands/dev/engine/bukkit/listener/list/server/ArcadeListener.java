package br.lands.dev.engine.bukkit.listener.list.server;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.arcade.objects.room.Room;
import br.lands.dev.engine.api.arcade.objects.room.enums.PlayerState;
import br.lands.dev.engine.api.arcade.objects.room.enums.RoomState;
import br.lands.dev.engine.api.arcade.objects.route.ArcadeRoute;
import br.lands.dev.engine.bukkit.event.list.arcade.ArcadeArenaEnterEvent;
import br.lands.dev.engine.bukkit.event.list.player.objects.PlayerVanishEnterEvent;
import br.lands.dev.engine.bukkit.event.list.account.objects.AccountNickChangeEvent;
import br.lands.dev.engine.bukkit.service.user.UserModel;
import br.lands.dev.engine.bukkit.util.tag.TagHandler;
import br.lands.dev.engine.account.metadata.tag.Tag;
import br.lands.dev.engine.server.enums.ServerType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ArcadeListener implements Listener {

    @EventHandler
    public void onArenaEnter(ArcadeArenaEnterEvent event) {
        Room arena = event.getArena();

        ArcadeRoute route = event.getRoute();

        Player player = event.getPlayer();

        if (!route.isState(PlayerState.PLAYING)) return;

        if (arena.isFull()) return;

        if (!arena.isReserved()) {
            if (!route.getCompanions().isEmpty()) {
                // Caso a rota tenha companheiros, enviar eles para a arena
                ServerType server = route.getArcade().getServer();

                // Pegar somente o necessário
                List<UUID> companions = new ArrayList<>(route.getCompanions());

                int maxCompanions = Math.max(0, route.getMaxPlayers() - 1);

                if (companions.size() > maxCompanions) {
                    companions = companions.subList(0, maxCompanions);
                }

                for (UUID id : companions) {
                    Account account = Engine.getAccountData().of(id);

                    if (account == null) continue;

                    // Não está no servidor, enviar para lá
                    if (!account.inServer(server))
                        account.redirectTo(arena, PlayerState.PLAYING);
                    else {
                        // Está no servidor, enviar para a sala

                        Player target = Bukkit.getPlayer(id);

                        if (target == null) continue;

                        UserModel model = UserModel.of(player.getUniqueId());

                        if (model == null) continue;

                        model.setState(PlayerState.PLAYING);

                        System.out.println("[Arena Enter] Enviando " + target.getName() + " para " + arena.id() + "...");

                        arena.onEnter(target);
                    }
                }
            }
        }

        // Se tiver reserva, cancelar agora
        if (arena.hasReserve(player.getUniqueId()))
            arena.removeReserve(player.getUniqueId());

    }

    @EventHandler
    public void onProfileNickChange(AccountNickChangeEvent event) {
        Account account = event.getAccount();

        UserModel user = UserModel.of(account.getId());

        if (user != null && user.hasArena()) {

            Room arena = user.getArena();

            if (arena.isState(RoomState.WAITING)) {
                TagHandler.updateTag(account, account.getTag());
            } else if (user.hasTeam()) {
                Tag tag = Tag.getColored(user.getTeam().getColor());

                if (tag != null) {
                    user.setTag(tag.getBuilder());

                    TagHandler.updateTag(account, tag.getBuilder());
                }
            }
        }
    }

    @EventHandler
    public void onPlayerVanishEnter(PlayerVanishEnterEvent event) {
        Player player = event.getPlayer();

        UserModel user = UserModel.of(player.getUniqueId());

        // Se existir o usuário, e ele estiver em uma arena
        if (user != null && user.hasArena()) {

            Room arena = user.getArena();

            user.setState(PlayerState.VANISH);
//
//            Engine.getExecutor().sync(() -> {
//                arena.hideAndShow(player);
//
//                System.out.println("[Vanish Enter] " + player.getName() + " foi escondido da arena " + arena.id() + "!");
//            }, 25);
        }
    }
}
