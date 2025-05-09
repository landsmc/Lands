package net.server.lands.engine.bukkit.listener.list.server;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.room.Room;
import net.server.lands.engine.api.arcade.objects.room.enums.PlayerState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.route.ArcadeRoute;
import net.server.lands.engine.bukkit.event.list.arcade.ArcadeArenaEnterEvent;
import net.server.lands.engine.bukkit.event.list.player.objects.PlayerVanishEnterEvent;
import net.server.lands.engine.bukkit.event.list.profile.objects.ProfileNickChangeEvent;
import net.server.lands.engine.bukkit.service.user.UserModel;
import net.server.lands.engine.bukkit.util.tag.TagHandler;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.tag.Tag;
import net.server.lands.engine.server.enums.ServerType;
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
                    Profile profile = Engine.getProfileData().of(id);

                    if (profile == null) continue;

                    // Não está no servidor, enviar para lá
                    if (!profile.inServer(server))
                        profile.redirectTo(arena, PlayerState.PLAYING);
                    else {
                        // Está no servidor, enviar para a sala

                        Player target = Bukkit.getPlayer(id);

                        if (target == null) continue;

                        UserModel model = UserModel.of(player.getUniqueId());

                        if (model == null) continue;

                        Room last = model.getArena();

                        if (last != null)
                            last.onQuit(target);

                        model.setOnlyState(PlayerState.PLAYING);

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
    public void onProfileNickChange(ProfileNickChangeEvent event) {
        Profile profile = event.getProfile();

        UserModel user = UserModel.of(profile.getId());

        if (user != null && user.hasArena()) {

            Room arena = user.getArena();

            if (arena.isState(RoomState.WAITING)) {
                TagHandler.updateTag(profile, profile.getTag());
            } else if (user.hasTeam()) {
                Tag tag = Tag.getColored(user.getTeam().getColor());

                if (tag != null) {
                    user.setTag(tag.getBuilder());

                    TagHandler.updateTag(profile, tag.getBuilder());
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

            arena.hideAndShow(player);
        }
    }
}
