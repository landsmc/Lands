package net.server.lands.arcade.game.list.arena.objects.kit.menu;

import net.server.lands.arcade.PvP;
import net.server.lands.arcade.game.list.arena.Arena;
import net.server.lands.arcade.game.list.arena.objects.controller.KitController;
import net.server.lands.arcade.game.list.arena.objects.kit.Kit;
import net.server.lands.engine.Constant;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.bukkit.api.menu.Menu;
import net.server.lands.engine.bukkit.api.menu.sound.MenuSound;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.profile.metadata.permission.Permission;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class DailyKitMenu extends Menu {

    public DailyKitMenu(Player player) {
        super(player, "Kit Diário", 3);
    }

    @Override
    public void build() {
        clear();

        for (int i = 0; i < 9; i++)
            add(i, Item.of(Material.STAINED_GLASS_PANE, 5).name("§r"));

        add(13, Item.of(Material.NETHER_STAR, "§aDescobrir Kit",
                        "§7Clique para girar a roleta",
                        "§7e ver o seu kit diário.",
                        "",
                        "§eClique para ver!")
                .click(event -> handleKitSelector()));

        for (int i = 18; i < 27; i++)
            add(i, Item.of(Material.STAINED_GLASS_PANE, 5).name("§r"));

        show();
    }

    public void handleKitSelector() {
        AtomicBoolean isRunning = new AtomicBoolean(true);

        List<Kit> kitsToGive = KitController.getKitsUserDontHave(getPlayer());

        if (kitsToGive.isEmpty()) {
            sound(MenuSound.ERROR);
            getPlayer().sendMessage("§cVocê já possui todos os kits!");
            return;
        }

        remove(13);

        int[] slotsToAnimate = {9, 10, 11, 12, 13, 14, 15, 16, 17}; // Slots a serem animados
        int interval = 3; // Intervalo em ticks entre as animações (1 tick = 1/20 de segundo)

        BukkitRunnable runnable = new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                if (!isRunning.get()) {
                    this.cancel();
                    return;
                }

                // Atualizar os slots com os itens em sequência
                for (int i = 0; i < slotsToAnimate.length; i++) {
                    int itemIndex = (index + i) % kitsToGive.size();

                    Kit kit = kitsToGive.get(itemIndex);

                    getHolder().setItem(slotsToAnimate[i], Item.fromStack(kit.getIcon())
                            .flags(ItemFlag.values())
                            .name("§a" + kit.getName()));
                }

                getPlayer().playSound(Sound.NOTE_PLING, 2, 2);

                // Incrementar o índice para a próxima iteração
                index = (index + 1) % kitsToGive.size();
            }
        };

        // Agendar a tarefa para rodar repetidamente
        runnable.runTaskTimer(PvP.getInstance(), 0, interval);

        // Agendar a parada da animação após um tempo (exemplo: 3 segundos)
        Engine.getExecutor().runTask(() -> {
            isRunning.set(false);

            // Escolher um item final aleatoriamente quando a animação parar com base nas probabilidades
            Kit kit = kitsToGive.get(Engine.getRandom().nextInt(kitsToGive.size()));

            Item item = Item.fromStack(kit.getIcon())
                    .flags(ItemFlag.values())
                    .name("§a" + kit.getName());

            // Colocar o item final no slot do meio
            getHolder().setItem(slotsToAnimate[slotsToAnimate.length / 2], item);

            // Limpar os outros slots animados
            for (int i = 0; i < slotsToAnimate.length; i++) {
                if (i != slotsToAnimate.length / 2) {
                    getHolder().setItem(slotsToAnimate[i], new ItemStack(Material.AIR));
                }
            }

            Profile account = Engine.getProfileController().of(getPlayer().getUniqueId());

            if (account != null) {
                account.setCooldown(Arena.DAILY_KIT_COOLDOWN, TimeUnit.DAYS.toMillis(1));

                account.setPermission(new Permission(kit.getPermission(), Constant.CONSOLE_ID,
                        System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1)));

                account.send("§aO seu kit diário é o " + kit.getName() + ".");
                account.sound(Sound.EXPLODE);

                Engine.getExecutor().runTask(this::close, 20L);
            } else
                getPlayer().sendMessage("§cOcorreu um problema ao definir o seu kit diário!");

        }, 60L);
    }
}
