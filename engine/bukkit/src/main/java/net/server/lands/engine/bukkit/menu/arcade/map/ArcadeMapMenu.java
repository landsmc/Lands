package net.server.lands.engine.bukkit.menu.arcade.map;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.arcade.objects.payload.ArcadePayload;
import net.server.lands.engine.api.arcade.objects.payload.room.RoomPayload;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomState;
import net.server.lands.engine.api.arcade.objects.room.enums.RoomType;
import net.server.lands.engine.api.arcade.objects.room.enums.Slot;
import net.server.lands.engine.api.arcade.objects.room.map.Map;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.api.party.Party;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class ArcadeMapMenu extends Menu {

    private final Profile profile;

    private final ArcadeType arcade;
    private final RoomType type;

    public ArcadeMapMenu(Player player, ArcadeType arcade, RoomType type, Menu last) {
        super(player, "Selecionar mapa", last, 5);

        this.profile = Engine.getProfileController().of(player.getUniqueId());

        this.arcade = arcade;
        this.type = type;
    }

    @Override
    public void build() {
        clear();

        ArcadePayload payload = Engine.getArcadeData().fromType(arcade);

        if (payload == null)
            addErrorButton("§cNão foi possível encontrar mapas...");
        else {
            List<Map> maps = payload.getMaps();

            int slot = 10, last = slot;
            for (Map map : maps) {
                List<RoomPayload> properties = payload.getPayloads(room -> room.getMap().getId() == map.getId() && room.getType().equals(type));

                int availableRooms = (int) properties.stream()
                        .filter(room -> room.getState().equals(RoomState.WAITING) || room.getState().equals(RoomState.STARTING))
                        .count();

                boolean request = availableRooms == 0;

                int finalSlot = slot;

                add(finalSlot, Item.of(Material.EMPTY_MAP, "§a" + map.getName(),
                                "",
                                "§7Salas:",
                                " §7Abertas: §a" + availableRooms,
                                " §7Total: §a" + properties.size(),
                                "",
                                "§eClique para " + (request ? "solicitar uma sala" : "jogar") + ".")
                        .updater(view -> {
                            if (!view.getTitle().equalsIgnoreCase(getTitle())) return;

                            Item item = getContents().get(finalSlot);

                            if (item == null) return;

                            item.lore(
                                    "",
                                    "§7Salas:",
                                    " §7Abertas: §a" + availableRooms,
                                    " §7Total: §a" + properties.size(),
                                    "",
                                    "§eClique para " + (request ? "solicitar uma sala" : "jogar") + "."
                            );

                            view.setItem(finalSlot, item);

                            getPlayer().updateInventory();
                        })
                        .click(event -> {
                            close();
                            sound(MenuSound.PAGINATED);

                            Slot slotType = arcade.getSlots().get(0);

                            Party party = profile.getParty();

                            if (party != null && !party.isUser(profile.getId())) {
                                profile.send("§cApenas o dono da party pode procurar salas.");
                                return;
                            }

                            /* Solicitar uma nova sala */
                            if (request) {
                                getPlayer().sendMessage("§aProcurando servidor...");

//                                new RoomRequestMessage(getPlayer().getUniqueId(), arcade, slotType, type, map.getId()).send();
                            } else {
                            }
                        }));

                slot++;
                if (slot == (last + 7)) {
                    slot += 2;
                    last = slot;
                }
            }
        }

        if (isReturnable())
            addBackButton();

        show();
    }
}
